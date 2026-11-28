package com.yubera.app.database

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.yubera.app.core.database.YuberaDatabase
import com.yubera.app.di.DatabaseModule
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RoomMigrationRuntimeTest {
    @Test
    fun legacyVersionThreeDatabaseUpgradesToCurrentAccountScopedSchema() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val name = "migration-v3-test.db"
        context.deleteDatabase(name)
        val legacy = context.openOrCreateDatabase(name, Context.MODE_PRIVATE, null)
        legacy.execSQL("CREATE TABLE anime_subscriptions (animeId TEXT NOT NULL, notificationsEnabled INTEGER NOT NULL, updatedAtEpochMillis INTEGER NOT NULL, PRIMARY KEY(animeId))")
        legacy.execSQL("INSERT INTO anime_subscriptions (animeId, notificationsEnabled, updatedAtEpochMillis) VALUES ('anime-legacy', 1, 100)")
        legacy.execSQL("CREATE TABLE anime_library (animeId TEXT NOT NULL, isFavorite INTEGER NOT NULL, isInWatchLater INTEGER NOT NULL, updatedAtEpochMillis INTEGER NOT NULL, PRIMARY KEY(animeId))")
        legacy.execSQL("INSERT INTO anime_library (animeId, isFavorite, isInWatchLater, updatedAtEpochMillis) VALUES ('anime-legacy', 1, 0, 100)")
        legacy.execSQL("CREATE TABLE anime_progress (animeId TEXT NOT NULL, seasonNumber INTEGER, episodeNumber INTEGER, positionMillis INTEGER NOT NULL, durationMillis INTEGER NOT NULL, updatedAtEpochMillis INTEGER NOT NULL, PRIMARY KEY(animeId))")
        legacy.execSQL("CREATE TABLE anime_episode_notifications (animeId TEXT NOT NULL, episodeNumber INTEGER NOT NULL, createdAtEpochMillis INTEGER NOT NULL, deliveredAtEpochMillis INTEGER, PRIMARY KEY(animeId, episodeNumber))")
        legacy.execSQL("INSERT INTO anime_episode_notifications (animeId, episodeNumber, createdAtEpochMillis, deliveredAtEpochMillis) VALUES ('anime-legacy', 6, 100, NULL)")
        legacy.execSQL("INSERT INTO anime_progress (animeId, seasonNumber, episodeNumber, positionMillis, durationMillis, updatedAtEpochMillis) VALUES ('anime-legacy', NULL, 5, 0, 0, 100)")
        legacy.execSQL("CREATE TABLE catalog_anime (animeId TEXT NOT NULL, title TEXT NOT NULL, originalTitle TEXT NOT NULL, year INTEGER NOT NULL, status TEXT NOT NULL, genresJson TEXT NOT NULL, payloadJson TEXT NOT NULL, position INTEGER NOT NULL, PRIMARY KEY(animeId))")
        legacy.execSQL("CREATE TABLE catalog_metadata (id INTEGER NOT NULL, revision INTEGER NOT NULL, updatedAt TEXT NOT NULL, PRIMARY KEY(id))")
        legacy.execSQL("CREATE TABLE news_articles (id INTEGER NOT NULL, title TEXT NOT NULL, summary TEXT NOT NULL, createdAt TEXT NOT NULL, commentsCount INTEGER NOT NULL, authorName TEXT NOT NULL, linkedTitle TEXT, category TEXT NOT NULL, sourceUrl TEXT NOT NULL, PRIMARY KEY(id))")
        legacy.version = 3
        legacy.close()

        val migrated = Room.databaseBuilder(context, YuberaDatabase::class.java, name)
            .addMigrations(*DatabaseModule.ALL_MIGRATIONS)
            .build()
        try {
            val sql = migrated.openHelper.readableDatabase
            val columns = sql.query("PRAGMA table_info(anime_episode_notifications)").use { cursor ->
                buildSet {
                    val index = cursor.getColumnIndexOrThrow("name")
                    while (cursor.moveToNext()) add(cursor.getString(index))
                }
            }
            assertTrue(columns.contains("accountId"))
            assertTrue(columns.contains("readAtEpochMillis"))
            assertTrue(columns.contains("deliveredAtEpochMillis"))
            val migratedNotificationCount = sql.query("SELECT COUNT(*) FROM anime_episode_notifications WHERE accountId = 'legacy-unassigned'").use { cursor -> cursor.moveToFirst(); cursor.getInt(0) }
            assertEquals(1, migratedNotificationCount)
            assertEquals(14, sql.version)

            runBlocking {
                val subscriptions = migrated.animeSubscriptionDao().getAll("legacy-unassigned")
                assertEquals(1, subscriptions.size)
                assertEquals("anime-legacy", subscriptions.single().animeId)
                val library = migrated.animeLibraryDao().getAll("legacy-unassigned")
                assertEquals(1, library.size)
                assertTrue(library.single().isFavorite)
                val progress = migrated.animeProgressDao().getAll("legacy-unassigned")
                assertEquals(5, progress.single().episodeNumber)
            }
        } finally {
            migrated.close()
            context.deleteDatabase(name)
        }
    }
}
