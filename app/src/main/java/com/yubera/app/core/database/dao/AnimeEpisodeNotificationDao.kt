package com.yubera.app.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import com.yubera.app.core.database.entity.AnimeEpisodeNotificationEntity

@Dao
interface AnimeEpisodeNotificationDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIfNew(entity: AnimeEpisodeNotificationEntity): Long

    @Query("SELECT * FROM anime_episode_notifications WHERE accountId = :accountId AND animeId = :animeId AND episodeNumber = :episodeNumber LIMIT 1")
    suspend fun getByEpisode(accountId: String, animeId: String, episodeNumber: Int): AnimeEpisodeNotificationEntity?

    @Query("UPDATE anime_episode_notifications SET deliveredAtEpochMillis = :deliveredAt WHERE accountId = :accountId AND animeId = :animeId AND episodeNumber = :episodeNumber")
    suspend fun markDelivered(accountId: String, animeId: String, episodeNumber: Int, deliveredAt: Long)

    @Query("SELECT COUNT(*) FROM anime_episode_notifications WHERE accountId = :accountId AND deliveredAtEpochMillis IS NOT NULL AND readAtEpochMillis IS NULL")
    fun observeUnreadDeliveredCount(accountId: String): Flow<Int>

    @Query("UPDATE anime_episode_notifications SET readAtEpochMillis = :readAt WHERE accountId = :accountId AND deliveredAtEpochMillis IS NOT NULL AND readAtEpochMillis IS NULL")
    suspend fun markAllDeliveredAsRead(accountId: String, readAt: Long)

    @Query("UPDATE anime_episode_notifications SET accountId = :accountId WHERE accountId = 'legacy-unassigned'")
    suspend fun claimLegacyRows(accountId: String): Int

    @Query("""
        SELECT animeId, episodeNumber, createdAtEpochMillis, deliveredAtEpochMillis, accountId, readAtEpochMillis
        FROM anime_episode_notifications
        WHERE accountId = :accountId AND deliveredAtEpochMillis IS NOT NULL
        ORDER BY deliveredAtEpochMillis DESC, createdAtEpochMillis DESC
    """)
    fun observeDeliveredNotifications(accountId: String): Flow<List<DeliveredEpisodeNotificationRow>>

    @Query("""
        UPDATE anime_episode_notifications
        SET readAtEpochMillis = :readAt
        WHERE accountId = :accountId AND animeId = :animeId AND episodeNumber = :episodeNumber
            AND deliveredAtEpochMillis IS NOT NULL AND readAtEpochMillis IS NULL
    """)
    suspend fun markNotificationRead(accountId: String, animeId: String, episodeNumber: Int, readAt: Long)

    @Query("""
        DELETE FROM anime_episode_notifications
        WHERE accountId = :accountId AND deliveredAtEpochMillis IS NOT NULL AND readAtEpochMillis IS NOT NULL
    """)
    suspend fun deleteReadNotifications(accountId: String): Int

    @Query("""
        DELETE FROM anime_episode_notifications
        WHERE accountId = :accountId AND animeId = :animeId AND episodeNumber = :episodeNumber
            AND deliveredAtEpochMillis IS NOT NULL
    """)
    suspend fun deleteNotification(accountId: String, animeId: String, episodeNumber: Int): Int

}


data class DeliveredEpisodeNotificationRow(
    val animeId: String,
    val episodeNumber: Int,
    val createdAtEpochMillis: Long,
    val deliveredAtEpochMillis: Long?,
    val accountId: String,
    val readAtEpochMillis: Long?
)
