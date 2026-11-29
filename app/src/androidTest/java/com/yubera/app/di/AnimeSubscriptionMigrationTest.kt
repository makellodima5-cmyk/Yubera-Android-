package com.yubera.app.di

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import org.junit.Assert.assertTrue
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AnimeSubscriptionMigrationTest {
    @Test
    fun migration14To15AddsNullableVoiceIdAndPreservesExistingSubscription() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val name = "anime_subscription_migration_14_15_test.db"
        context.deleteDatabase(name)
        val helper = FrameworkSQLiteOpenHelperFactory().create(
            SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(name)
                .callback(object : SupportSQLiteOpenHelper.Callback(14) {
                    override fun onCreate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                        db.execSQL(
                            "CREATE TABLE anime_subscriptions (animeId TEXT NOT NULL, notificationsEnabled INTEGER NOT NULL, " +
                                "updatedAtEpochMillis INTEGER NOT NULL, lastKnownEpisodesAired INTEGER, " +
                                "isSubscribed INTEGER NOT NULL DEFAULT 1, accountId TEXT NOT NULL DEFAULT 'legacy-unassigned', " +
                                "PRIMARY KEY(accountId, animeId))"
                        )
                        db.execSQL(
                            "INSERT INTO anime_subscriptions (animeId, notificationsEnabled, updatedAtEpochMillis, " +
                                "lastKnownEpisodesAired, isSubscribed, accountId) VALUES ('anime-1', 1, 123, 12, 1, 'test-account')"
                        )
                    }

                    override fun onUpgrade(db: androidx.sqlite.db.SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
                })
                .build()
        )
        try {
            val database = helper.writableDatabase
            DatabaseModule.MIGRATION_14_15.migrate(database)
            val columns = database.query("PRAGMA table_info(anime_subscriptions)")
            var voiceColumnFound = false
            while (columns.moveToNext()) {
                if (columns.getString(columns.getColumnIndexOrThrow("name")) == "voiceId") voiceColumnFound = true
            }
            columns.close()
            assertTrue(voiceColumnFound)

            val row = database.query(
                "SELECT voiceId, notificationsEnabled, lastKnownEpisodesAired FROM anime_subscriptions WHERE accountId='test-account' AND animeId='anime-1'"
            )
            assertTrue(row.moveToFirst())
            assertNull(row.getString(row.getColumnIndexOrThrow("voiceId")))
            assertTrue(row.getInt(row.getColumnIndexOrThrow("notificationsEnabled")) == 1)
            assertTrue(row.getInt(row.getColumnIndexOrThrow("lastKnownEpisodesAired")) == 12)
            row.close()
        } finally {
            helper.close()
            context.deleteDatabase(name)
        }
    }
}
