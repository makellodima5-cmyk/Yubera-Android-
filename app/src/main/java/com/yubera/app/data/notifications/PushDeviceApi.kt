package com.yubera.app.data.notifications

import kotlinx.serialization.Serializable
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.HTTP
import retrofit2.http.POST

interface PushDeviceApi {
    @POST("api/notifications/push-device")
    suspend fun register(
        @Header("Authorization") authorization: String,
        @Body request: PushDeviceRequest
    ): PushDeviceResponse

    @HTTP(method = "DELETE", path = "api/notifications/push-device", hasBody = true)
    suspend fun unregister(
        @Header("Authorization") authorization: String,
        @Body request: PushDeviceRequest
    ): PushDeviceResponse
}

@Serializable
data class PushDeviceRequest(
    val token: String,
    val platform: String = "android"
)

@Serializable
data class PushDeviceResponse(
    val ok: Boolean = false
)
