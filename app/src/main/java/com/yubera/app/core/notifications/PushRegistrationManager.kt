package com.yubera.app.core.notifications

import android.content.Context
import com.google.android.gms.tasks.Task
import com.google.firebase.FirebaseApp
import com.google.firebase.messaging.FirebaseMessaging
import com.yubera.app.core.session.ActiveAccountStore
import com.yubera.app.core.session.SecureTokenStore
import com.yubera.app.data.notifications.PushDeviceApi
import com.yubera.app.data.notifications.PushDeviceRequest
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

@Singleton
class PushRegistrationManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val api: PushDeviceApi,
    private val tokenStore: SecureTokenStore,
    private val activeAccountStore: ActiveAccountStore
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun scheduleRegisterCurrentDevice() {
        val app = firebaseApp() ?: return
        FirebaseMessaging.getInstance(app).token
            .addOnSuccessListener(::scheduleRegisterToken)
            .addOnFailureListener { error ->
                android.util.Log.w(TAG, "Unable to obtain Firebase registration token.", error)
            }
    }

    fun scheduleRegisterToken(token: String) {
        if (token.isBlank()) return
        scope.launch {
            repeat(MAX_REGISTER_ATTEMPTS) { attempt ->
                try {
                    registerToken(token)
                    return@launch
                } catch (error: Exception) {
                    if (attempt == MAX_REGISTER_ATTEMPTS - 1) {
                        android.util.Log.w(TAG, "Unable to register Android push token.", error)
                    } else {
                        delay(RETRY_DELAY_MILLIS * (attempt + 1))
                    }
                }
            }
        }
    }

    suspend fun unregisterCurrentDevice() {
        clearLocalRegistration()
        val app = firebaseApp() ?: return
        try {
            val accessToken = tokenStore.getAccessToken()
            val accountId = tokenStore.getAccountId()?.takeIf(String::isNotBlank)
            if (accessToken != null && accountId != null && activeAccountStore.currentAccountId() == accountId) {
                val token = FirebaseMessaging.getInstance(app).token.awaitTask()
                if (token.isNotBlank()) api.unregister("Bearer $accessToken", PushDeviceRequest(token))
            }
        } finally {
            // If the API is temporarily unavailable, invalidate this token locally.
            // Any late push is also suppressed by isRegisteredForCurrentAccount().
            runCatching { FirebaseMessaging.getInstance(app).deleteToken().awaitTask() }
        }
    }

    fun isRegisteredForCurrentAccount(): Boolean {
        val accountId = activeAccountStore.currentAccountId()?.takeIf(String::isNotBlank) ?: return false
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_REGISTERED_ACCOUNT_ID, null) == accountId
    }

    private suspend fun registerToken(token: String) {
        val accessToken = tokenStore.getAccessToken() ?: return
        val accountId = tokenStore.getAccountId()?.takeIf(String::isNotBlank) ?: return
        if (activeAccountStore.currentAccountId() != accountId) return
        val preferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (preferences.getString(KEY_REGISTERED_ACCOUNT_ID, null) != accountId) {
            preferences.edit().remove(KEY_REGISTERED_ACCOUNT_ID).apply()
        }
        api.register("Bearer $accessToken", PushDeviceRequest(token))
        preferences.edit().putString(KEY_REGISTERED_ACCOUNT_ID, accountId).apply()
    }

    private fun clearLocalRegistration() {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .remove(KEY_REGISTERED_ACCOUNT_ID)
            .apply()
    }

    private fun firebaseApp(): FirebaseApp? =
        FirebaseApp.getApps(context).firstOrNull { it.name == FirebaseApp.DEFAULT_APP_NAME }

    private suspend fun <T> Task<T>.awaitTask(): T =
        suspendCancellableCoroutine { continuation ->
            addOnSuccessListener { value ->
                if (continuation.isActive) continuation.resume(value)
            }
            addOnFailureListener { error ->
                if (continuation.isActive) continuation.resumeWithException(error)
            }
            addOnCanceledListener {
                if (continuation.isActive) continuation.cancel()
            }
        }

    private companion object {
        const val TAG = "YuberaPush"
        const val PREFS_NAME = "yubera_push_registration"
        const val KEY_REGISTERED_ACCOUNT_ID = "registered_account_id"
        const val MAX_REGISTER_ATTEMPTS = 3
        const val RETRY_DELAY_MILLIS = 2_000L
    }
}
