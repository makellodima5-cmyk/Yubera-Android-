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
        val app = firebaseApp() ?: return
        val accessToken = tokenStore.getAccessToken() ?: return
        val accountId = tokenStore.getAccountId()?.takeIf(String::isNotBlank) ?: return
        if (activeAccountStore.currentAccountId() != accountId) return
        val token = FirebaseMessaging.getInstance(app).token.awaitTask()
        if (token.isNotBlank()) {
            api.unregister("Bearer $accessToken", PushDeviceRequest(token))
        }
    }

    private suspend fun registerToken(token: String) {
        val accessToken = tokenStore.getAccessToken() ?: return
        val accountId = tokenStore.getAccountId()?.takeIf(String::isNotBlank) ?: return
        if (activeAccountStore.currentAccountId() != accountId) return
        api.register("Bearer $accessToken", PushDeviceRequest(token))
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
        const val MAX_REGISTER_ATTEMPTS = 3
        const val RETRY_DELAY_MILLIS = 2_000L
    }
}
