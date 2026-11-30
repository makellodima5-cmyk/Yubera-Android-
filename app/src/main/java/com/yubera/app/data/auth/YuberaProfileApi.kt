package com.yubera.app.data.auth

import kotlinx.serialization.Serializable
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerializationException
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonPrimitive
import retrofit2.HttpException
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Query

interface YuberaProfileApi {
    @GET("api/yubera/community?action=me")
    suspend fun getMyProfile(@Header("Authorization") authorization: String): YuberaCommunityResponse

    @GET("api/yubera/community")
    suspend fun getPeople(
        @Header("Authorization") authorization: String,
        @Query("action") action: String = "friends",
        @Query("page") page: Int = 0,
        @Query("direction") direction: String? = null,
        @Query("q") query: String? = null
    ): YuberaPeopleResponse

    @GET("api/yubera/community")
    suspend fun getPublicProfile(
        @Header("Authorization") authorization: String,
        @Query("action") action: String = "profile",
        @Query("userId") userId: String
    ): YuberaPublicProfileResponse

    @GET("api/yubera/community")
    suspend fun getCollection(
        @Header("Authorization") authorization: String,
        @Query("action") action: String = "collection",
        @Query("id") collectionId: String
    ): YuberaCollectionDetailResponse

    @POST("api/yubera/community")
    suspend fun communityAction(
        @Header("Authorization") authorization: String,
        @Body request: YuberaCommunityActionRequest
    ): YuberaProfileUpdateResponse

    @POST("api/yubera/community")
    suspend fun updateProfile(
        @Header("Authorization") authorization: String,
        @Body request: YuberaProfileUpdateRequest
    ): YuberaProfileUpdateResponse
}

object JsonBooleanIntSerializer : KSerializer<Boolean> {
    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("YuberaBooleanInt", PrimitiveKind.BOOLEAN)

    override fun deserialize(decoder: Decoder): Boolean {
        if (decoder is JsonDecoder) {
            val primitive = decoder.decodeJsonElement() as? JsonPrimitive
                ?: throw SerializationException("Expected boolean or integer 0/1")
            return when {
                primitive.isString -> when (primitive.content.lowercase()) {
                    "true", "1" -> true
                    "false", "0" -> false
                    else -> throw SerializationException("Expected boolean or integer 0/1")
                }
                primitive.content == "true" -> true
                primitive.content == "false" -> false
                primitive.content == "1" -> true
                primitive.content == "0" -> false
                else -> throw SerializationException("Expected boolean or integer 0/1")
            }
        }
        return decoder.decodeBoolean()
    }

    override fun serialize(encoder: Encoder, value: Boolean) = encoder.encodeBoolean(value)
}

internal fun safeYuberaHttpError(exception: HttpException): String {
    val code = runCatching {
        val raw = exception.response()?.errorBody()?.string().orEmpty()
        val json = kotlinx.serialization.json.Json { ignoreUnknownKeys = true }
        val payload = json.parseToJsonElement(raw) as? JsonObject
        payload?.get("error")?.jsonPrimitive?.content
    }.getOrNull()
    val safeCode = code?.takeIf { it.matches(Regex("[a-z0-9_]{1,64}")) }
    val suffix = safeCode?.let { " (" + it + ")" }.orEmpty()
    return when (exception.code()) {
        400 -> "Сервер отклонил изменения профиля" + suffix + "."
        401 -> "Сессия истекла. Войдите заново."
        403 -> "Недостаточно прав для этого изменения" + suffix + "."
        413 -> "Изображение слишком большое" + suffix + "."
        else -> "Не удалось сохранить профиль (HTTP " + exception.code() + ")" + suffix + "."
    }
}

@Serializable
data class YuberaCommunityResponse(
    val authenticated: Boolean = false,
    val profile: YuberaCommunityProfile? = null,
    val collections: List<YuberaCollectionSummary> = emptyList()
)

@Serializable
data class YuberaCommunityProfile(
    val id: String = "",
    val displayName: String = "",
    val customName: String? = null,
    val username: String? = null,
    val photoUrl: String? = null,
    val avatarUrl: String? = null,
    val avatarDataUrl: String? = null,
    val createdAt: String? = null,
    val bio: String = "",
    val avatarFrame: String? = null,
    val availableSupportFrames: List<String> = emptyList(),
    val availableAdminFrames: List<String> = emptyList(),
    val isAdmin: Boolean = false,
    val visibility: String = "private",
    val isPlus: Boolean = false,
    val publicCollections: Int = 0,
    val publicTitles: Int = 0,
    val collectionLikes: Int = 0,
    val personalCollections: Int = 0,
    val personalTitles: Int = 0,
    val personalCollectionLikes: Int = 0,
    val followers: Int = 0,
    val following: Int = 0,
    val support: YuberaSupportStatus? = null,
    val xp: YuberaXpStatus? = null,
    val stats: YuberaProfileStats? = null,
    val isFollowing: Boolean = false
)

@Serializable
data class YuberaProfileStats(
    val favorites: Int = 0,
    val watchlist: Int = 0,
    val history: Int = 0
)

@Serializable
data class YuberaCollectionSummary(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val cover_key: String? = null,
    val is_public: Int = 0,
    val is_pinned: Int = 0,
    val title_count: Int = 0,
    val like_count: Int = 0,
    @Serializable(with = JsonBooleanIntSerializer::class) val liked: Boolean = false,
    val animeIds: List<String> = emptyList()
)

@Serializable
data class YuberaXpStatus(
    val total: Int = 0,
    val level: Int = 1,
    val title: String = "",
    val remaining: Int = 0,
    val progress: Float = 0f,
    val nextLevel: Int? = null,
    val nextTitle: String? = null,
    val nextThreshold: Int? = null
)

@Serializable
data class YuberaSupportStatus(
    val level: Int = 0,
    val title: String = "",
    val total: Int = 0
)

@Serializable
data class YuberaProfileUpdateRequest(
    val action: String = "profile.update",
    val bio: String,
    val visibility: String,
    val avatarFrame: String?,
    val avatarDataUrl: String? = null
)

@Serializable
data class YuberaProfileUpdateResponse(
    val ok: Boolean = false,
    val error: String? = null,
    val id: String? = null,
    val following: Boolean? = null
)


@Serializable
data class YuberaPeopleResponse(
    val users: List<YuberaCommunityPerson> = emptyList(),
    val total: Int = 0,
    val hasMore: Boolean = false,
    val error: String? = null
)

@Serializable
data class YuberaCommunityPerson(
    val id: String = "",
    val telegram_first_name: String = "",
    val telegram_last_name: String? = null,
    val telegram_username: String? = null,
    val telegram_photo_url: String? = null,
    val bio: String? = null,
    val avatar_frame: String? = null,
    @Serializable(with = JsonBooleanIntSerializer::class) val is_following: Boolean = false,
    val created_at: String? = null
) {
    val displayName: String
        get() = listOfNotNull(telegram_first_name.takeIf(String::isNotBlank), telegram_last_name?.takeIf(String::isNotBlank))
            .joinToString(" ").ifBlank { telegram_username?.takeIf(String::isNotBlank) ?: "Пользователь" }
}

@Serializable
data class YuberaPublicProfileResponse(
    val profile: YuberaCommunityProfile? = null,
    val collections: List<YuberaCollectionSummary> = emptyList(),
    val error: String? = null,
    val isFollowing: Boolean = false
)

@Serializable
data class YuberaCollectionDetailResponse(
    val collection: YuberaCollectionSummary? = null,
    val items: List<YuberaCollectionItem> = emptyList(),
    val titleLimit: Int = 50,
    val error: String? = null
)

@Serializable
data class YuberaCollectionItem(
    val anime_id: String = "",
    val position: Int = 0,
    val added_at: String? = null
)

@Serializable
data class YuberaCommunityActionRequest(
    val action: String,
    val userId: String? = null,
    val following: Boolean? = null,
    val id: String? = null,
    val title: String? = null,
    val description: String? = null,
    val coverKey: String? = null,
    val isPublic: Boolean? = null,
    val animeId: String? = null,
    val pinned: Boolean? = null,
    val liked: Boolean? = null
)
