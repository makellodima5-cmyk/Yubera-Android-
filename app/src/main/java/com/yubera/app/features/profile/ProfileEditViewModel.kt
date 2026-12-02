package com.yubera.app.features.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yubera.app.core.session.NativeAuthRepository
import com.yubera.app.data.auth.YuberaProfileApi
import com.yubera.app.data.auth.YuberaCommunityProfile
import com.yubera.app.data.auth.YuberaCommunityResponse
import com.yubera.app.data.auth.YuberaProfileUpdateRequest
import com.yubera.app.data.auth.safeYuberaHttpError
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.InputStream
import java.io.ByteArrayOutputStream

data class ProfileEditState(
    val profile: YuberaCommunityProfile? = null,
    val bio: String = "",
    val visibility: String = "private",
    val selectedFrame: String? = null,
    val selectedAvatarUri: String? = null,
    val category: String = "support",
    val loading: Boolean = true,
    val saving: Boolean = false,
    val error: String? = null,
    val saved: Boolean = false
)

internal const val MAX_AVATAR_INPUT_BYTES = 2 * 1024 * 1024

internal fun readAvatarInputBounded(input: InputStream): ByteArray? {
    val output = ByteArrayOutputStream()
    val buffer = ByteArray(8 * 1024)
    var total = 0
    while (true) {
        val count = input.read(buffer)
        if (count < 0) break
        total += count
        if (total > MAX_AVATAR_INPUT_BYTES) return null
        output.write(buffer, 0, count)
    }
    return output.toByteArray().takeIf { it.isNotEmpty() }
}

@HiltViewModel
class ProfileEditViewModel @Inject constructor(
    private val api: YuberaProfileApi,
    private val auth: NativeAuthRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {
    private val mutable = MutableStateFlow(ProfileEditState())
    val state = mutable.asStateFlow()
    private val profileCache = context.getSharedPreferences("yubera_profile_cache", Context.MODE_PRIVATE)
    private val profileJson = Json { ignoreUnknownKeys = true }

    private var profileAccountId: String? = null
    private var loadJob: kotlinx.coroutines.Job? = null

    fun load() {
        loadJob?.cancel()
        mutable.value = mutable.value.copy(loading = true, error = null)
        loadJob = viewModelScope.launch {
            val accountId = auth.getStoredAccountId()
            if (profileAccountId != accountId) {
                profileAccountId = accountId
                mutable.value = ProfileEditState(loading = true)
            }
            if (accountId != null) {
                profileCache.getString("community_${accountId}", null)?.let { cached ->
                    runCatching { profileJson.decodeFromString<YuberaCommunityResponse>(cached) }
                        .getOrNull()?.profile?.let { p ->
                            if (profileAccountId == accountId && mutable.value.profile == null) {
                                mutable.value = mutable.value.copy(
                                    profile = p, bio = p.bio, visibility = p.visibility, selectedFrame = p.avatarFrame,
                                    category = initialFrameCategory(p)
                                )
                            }
                        }
                }
            }
            val authorization = auth.getSessionAuthorization()
            if (authorization == null || accountId == null) {
                mutable.value = mutable.value.copy(loading = false, error = "Войдите в аккаунт YUBERA.")
                return@launch
            }
            try {
                val result = api.getMyProfile(authorization)
                if (auth.getStoredAccountId() != accountId) {
                    mutable.value = ProfileEditState(loading = false, error = "Аккаунт изменился. Загрузите профиль заново.")
                    return@launch
                }
                val p = result.profile
                if (!result.authenticated || p == null) {
                    mutable.value = mutable.value.copy(loading = false, error = "Профиль не найден. Войдите в аккаунт заново.")
                    return@launch
                }
                mutable.value = ProfileEditState(
                    profile = p, bio = p.bio, visibility = p.visibility, selectedFrame = p.avatarFrame,
                    category = profileFrameCategory(p.avatarFrame, p.isAdmin), loading = false
                )
                profileCache.edit().putString("community_${accountId}", profileJson.encodeToString(result)).apply()
            } catch (cause: Exception) {
                if (cause is kotlinx.coroutines.CancellationException) throw cause
                if (auth.getStoredAccountId() != accountId) {
                    mutable.value = ProfileEditState(loading = false, error = "Аккаунт изменился. Загрузите профиль заново.")
                    return@launch
                }
                mutable.value = mutable.value.copy(loading = false, error = "Не удалось загрузить профиль. Сохранённые данные доступны офлайн.")
            }
        }
    }

    fun setBio(value: String) = mutable.value.let { mutable.value = it.copy(bio = value.take(250)) }
    fun setVisibility(value: String) = mutable.value.let { mutable.value = it.copy(visibility = value) }
    fun setCategory(value: String) = mutable.value.let { mutable.value = it.copy(category = value) }
    fun setFrame(value: String?) = mutable.value.let { mutable.value = it.copy(selectedFrame = value) }
    fun setAvatarUri(value: String?) = mutable.value.let { mutable.value = it.copy(selectedAvatarUri = value) }

    private fun initialFrameCategory(profile: YuberaCommunityProfile): String = profileFrameCategory(profile.avatarFrame, profile.isAdmin)


private suspend fun compressAvatar(uri: Uri): String? = withContext(Dispatchers.IO) {
        var source: Bitmap? = null
        var cropped: Bitmap? = null
        var resized: Bitmap? = null
        try {
            val raw = context.contentResolver.openInputStream(uri)?.use(::readAvatarInputBounded) ?: return@withContext null
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(raw, 0, raw.size, bounds)
            var sampleSize = 1
            val maxDimension = maxOf(bounds.outWidth, bounds.outHeight)
            while (maxDimension / sampleSize > 1024) sampleSize *= 2
            val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sampleSize.coerceAtLeast(1) }
            val decoded = BitmapFactory.decodeByteArray(raw, 0, raw.size, decodeOptions) ?: return@withContext null
            source = decoded
            val side = minOf(decoded.width, decoded.height)
            val x = (decoded.width - side) / 2
            val y = (decoded.height - side) / 2
            val cropBitmap = if (side == decoded.width && side == decoded.height) decoded else Bitmap.createBitmap(decoded, x, y, side, side)
            cropped = cropBitmap
            val scaledBitmap = if (cropBitmap.width == 512 && cropBitmap.height == 512) cropBitmap else Bitmap.createScaledBitmap(cropBitmap, 512, 512, true)
            resized = scaledBitmap
            var quality = 82
            var bytes: ByteArray
            do {
                val output = java.io.ByteArrayOutputStream()
                scaledBitmap.compress(Bitmap.CompressFormat.JPEG, quality, output)
                bytes = output.toByteArray()
                quality -= 7
            } while (bytes.size > 140_000 && quality >= 45)
            if (bytes.size > 150_000) return@withContext null
            "data:image/jpeg;base64," + Base64.encodeToString(bytes, Base64.NO_WRAP)
        } catch (cancelled: kotlinx.coroutines.CancellationException) {
            throw cancelled
        } catch (_: Exception) { null }
        finally {
            if (resized != null) resized.recycle()
            if (cropped != null && cropped !== resized) cropped.recycle()
            if (source != null && source !== cropped && source !== resized) source.recycle()
        }
    }

    fun save(onSaved: () -> Unit) {
        val s = mutable.value
        if (s.saving || s.profile == null) return
        val p = s.profile
        val accountId = profileAccountId
        if (accountId == null || auth.getStoredAccountId() != accountId) {
            mutable.value = s.copy(error = "Аккаунт изменился. Загрузите профиль заново перед сохранением.")
            return
        }
        val frame = s.selectedFrame
        if (frame != null) {
            val available = isProfileFrameAvailable(frame, p)
            if (!available) {
                mutable.value = s.copy(error = "Выбранная рамка недоступна для вашего аккаунта. Выберите другую рамку.")
                return
            }
        }
        viewModelScope.launch {
            mutable.value = s.copy(saving = true, error = null)
            val authorization = auth.getSessionAuthorization()
            if (authorization == null || auth.getStoredAccountId() != accountId) {
                mutable.value = mutable.value.copy(saving = false, error = "Сессия или аккаунт изменились. Загрузите профиль заново.")
                return@launch
            }
            try {
                val compressedAvatar = if (s.selectedAvatarUri != null) compressAvatar(Uri.parse(s.selectedAvatarUri)) else null
                if (s.selectedAvatarUri != null && compressedAvatar == null) throw IllegalStateException("Не удалось обработать изображение. Выберите другой файл.")
                if (auth.getStoredAccountId() != accountId) {
                    mutable.value = mutable.value.copy(saving = false, error = "Аккаунт изменился. Загрузите профиль заново.")
                    return@launch
                }
                val result = api.updateProfile(authorization, YuberaProfileUpdateRequest(
                    bio = s.bio, visibility = s.visibility, avatarFrame = s.selectedFrame,
                    avatarDataUrl = compressedAvatar
                ))
                if (!result.ok) throw IllegalStateException(result.error ?: "Не удалось сохранить профиль.")
                if (auth.getStoredAccountId() != accountId) {
                    mutable.value = mutable.value.copy(saving = false, error = "Аккаунт изменился во время сохранения. Повторно загрузите профиль.")
                    return@launch
                }
                val refreshed = try {
                    api.getMyProfile(authorization)
                } catch (cancelled: kotlinx.coroutines.CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    null
                }
                if (auth.getStoredAccountId() != accountId) {
                    mutable.value = mutable.value.copy(saving = false, error = "Аккаунт изменился после сохранения. Повторно загрузите профиль.")
                    return@launch
                }
                if (refreshed?.profile != null && refreshed.authenticated) {
                    val updatedProfile = refreshed.profile
                    profileCache.edit().putString("community_${accountId}", profileJson.encodeToString(refreshed)).apply()
                    mutable.value = mutable.value.copy(
                        profile = updatedProfile,
                        bio = updatedProfile.bio,
                        visibility = updatedProfile.visibility,
                        selectedFrame = updatedProfile.avatarFrame,
                        category = profileFrameCategory(updatedProfile.avatarFrame, updatedProfile.isAdmin),
                        selectedAvatarUri = null,
                        saving = false,
                        saved = true
                    )
                } else {
                    // The POST returned ok=true; the server has confirmed the write.
                    mutable.value = mutable.value.copy(
                        bio = s.bio,
                        visibility = s.visibility,
                        profile = p.copy(bio = s.bio, visibility = s.visibility, avatarFrame = s.selectedFrame),
                        saving = false,
                        saved = true
                    )
                }
                onSaved()
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                val message = if (e is retrofit2.HttpException) safeYuberaHttpError(e)
                else e.message ?: "Ошибка сохранения. Изменения не потеряны."
                mutable.value = mutable.value.copy(saving = false, error = message)
            }
        }
    }
}

internal fun profileFrameCategory(frame: String?, isAdmin: Boolean): String = when {
    frame?.startsWith("Admin_Frame_") == true || frame == "Ramka_Admin_01.webp" -> if (isAdmin) "admin" else "support"
    frame?.startsWith("YUBERA_Plus_Avatar_Frame_") == true -> "plus"
    else -> "support"
}



internal fun isProfileFrameAvailable(frame: String, profile: YuberaCommunityProfile): Boolean = when {
    frame.startsWith("YUBERA_Plus_Avatar_Frame_") -> profile.isPlus
    frame.startsWith("Admin_Frame_") || frame == "Ramka_Admin_01.webp" -> profile.isAdmin && frame in profile.availableAdminFrames
    else -> frame in profile.availableSupportFrames
}
