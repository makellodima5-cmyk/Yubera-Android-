package com.yubera.app.core.database

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.yubera.app.core.database.entity.AnimeEpisodeNotificationEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AnimeEpisodeNotificationDaoTest {
    @Test
    fun notificationRowsAreDeduplicatedPerAccountAndTrackDeliveryAndReadState() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val database = Room.inMemoryDatabaseBuilder(context, YuberaDatabase::class.java).build()
        try {
            val dao = database.animeEpisodeNotificationDao()

            val firstInsert = dao.insertIfNew(
                notification(accountId = "account-a", episodeNumber = 12, createdAt = 100L)
            )
            val duplicateInsert = dao.insertIfNew(
                notification(accountId = "account-a", episodeNumber = 12, createdAt = 200L)
            )
            val sameEpisodeForAnotherAccount = dao.insertIfNew(
                notification(accountId = "account-b", episodeNumber = 12, createdAt = 300L)
            )

            assertNotEquals(-1L, firstInsert)
            assertEquals(-1L, duplicateInsert)
            assertNotEquals(-1L, sameEpisodeForAnotherAccount)
            assertEquals(0, dao.observeUnreadDeliveredCount("account-a").first())
            assertEquals(0, dao.observeUnreadDeliveredCount("account-b").first())

            dao.markDelivered("account-a", "anime-42", 12, deliveredAt = 400L)

            val delivered = dao.getByEpisode("account-a", "anime-42", 12)
            assertNotNull(delivered)
            assertEquals(400L, delivered?.deliveredAtEpochMillis)
            assertEquals(1, dao.observeUnreadDeliveredCount("account-a").first())
            assertEquals(0, dao.observeUnreadDeliveredCount("account-b").first())

            dao.markAllDeliveredAsRead("account-a", readAt = 500L)

            val read = dao.getByEpisode("account-a", "anime-42", 12)
            assertEquals(500L, read?.readAtEpochMillis)
            assertEquals(0, dao.observeUnreadDeliveredCount("account-a").first())

            // Reading or delivering one account's notification must not mutate another account's row.
            val otherAccount = dao.getByEpisode("account-b", "anime-42", 12)
            assertNotNull(otherAccount)
            assertNull(otherAccount?.deliveredAtEpochMillis)
            assertNull(otherAccount?.readAtEpochMillis)
            assertEquals(0, dao.observeUnreadDeliveredCount("account-b").first())
        } finally {
            database.close()
        }
    }

    @Test
    fun deliveredNotificationFeedIsAccountScopedAndReadRowsCanBeDeleted() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val database = Room.inMemoryDatabaseBuilder(context, YuberaDatabase::class.java).build()
        try {
            val dao = database.animeEpisodeNotificationDao()
            dao.insertIfNew(notification(accountId = "account-a", episodeNumber = 7, createdAt = 100L))
            dao.insertIfNew(notification(accountId = "account-b", episodeNumber = 8, createdAt = 200L))
            dao.markDelivered("account-a", "anime-42", 7, deliveredAt = 300L)

            val delivered = dao.observeDeliveredNotifications("account-a").first()
            assertEquals(1, delivered.size)
            assertEquals("anime-42", delivered.single().animeId)
            assertEquals(7, delivered.single().episodeNumber)
            assertEquals("account-a", delivered.single().accountId)
            assertNull(delivered.single().readAtEpochMillis)

            dao.markNotificationRead("account-a", "anime-42", 7, readAt = 400L)
            val read = dao.observeDeliveredNotifications("account-a").first()
            assertEquals(400L, read.single().readAtEpochMillis)
            assertEquals(1, dao.deleteReadNotifications("account-a"))
            assertTrue(dao.observeDeliveredNotifications("account-a").first().isEmpty())
            assertTrue(dao.observeDeliveredNotifications("account-b").first().isEmpty())
        } finally {
            database.close()
        }
    }

    @Test
    fun deletingOneNotificationDoesNotDeleteOtherRowsOrAccounts() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val database = Room.inMemoryDatabaseBuilder(context, YuberaDatabase::class.java).build()
        try {
            val dao = database.animeEpisodeNotificationDao()
            dao.insertIfNew(notification(accountId = "account-a", episodeNumber = 7, createdAt = 100L))
            dao.insertIfNew(notification(accountId = "account-a", episodeNumber = 8, createdAt = 200L))
            dao.insertIfNew(notification(accountId = "account-b", episodeNumber = 7, createdAt = 300L))
            dao.markDelivered("account-a", "anime-42", 7, deliveredAt = 400L)
            dao.markDelivered("account-a", "anime-42", 8, deliveredAt = 500L)
            dao.markDelivered("account-b", "anime-42", 7, deliveredAt = 600L)

            assertEquals(1, dao.deleteNotification("account-a", "anime-42", 7))
            val accountA = dao.observeDeliveredNotifications("account-a").first()
            val accountB = dao.observeDeliveredNotifications("account-b").first()
            assertEquals(listOf(8), accountA.map { it.episodeNumber })
            assertEquals(listOf(7), accountB.map { it.episodeNumber })
        } finally {
            database.close()
        }
    }

    private fun notification(
        accountId: String,
        episodeNumber: Int,
        createdAt: Long
    ) = AnimeEpisodeNotificationEntity(
        animeId = "anime-42",
        episodeNumber = episodeNumber,
        createdAtEpochMillis = createdAt,
        accountId = accountId
    )
}
