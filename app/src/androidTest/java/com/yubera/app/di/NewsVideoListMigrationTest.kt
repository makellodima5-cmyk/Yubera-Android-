package com.yubera.app.di

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NewsVideoListMigrationTest {
    @Test
    fun migration16To17AddsNullableVideoListWithoutChangingExistingRows() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val name = "news_video_list_16_17_test.db"
        context.deleteDatabase(name)
        val helper = FrameworkSQLiteOpenHelperFactory().create(
            SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(name)
                .callback(object : SupportSQLiteOpenHelper.Callback(16) {
                    override fun onCreate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                        db.execSQL(
                            "CREATE TABLE news_articles (id INTEGER NOT NULL, title TEXT NOT NULL, summary TEXT NOT NULL, " +
                                "createdAt TEXT NOT NULL, commentsCount INTEGER NOT NULL, authorName TEXT NOT NULL, " +
                                "linkedTitle TEXT, category TEXT NOT NULL, sourceUrl TEXT NOT NULL, imageUrl TEXT, " +
                                "videoUrl TEXT, bodyText TEXT, linkedAnimeId INTEGER, lastFetchedAtEpochMillis INTEGER, " +
                                "feedFetchedAtEpochMillis INTEGER, isInFeed INTEGER NOT NULL DEFAULT 0, PRIMARY KEY(id))"
                        )
                        db.execSQL(
                            "INSERT INTO news_articles (id, title, summary, createdAt, commentsCount, authorName, category, sourceUrl, videoUrl, isInFeed) " +
                                "VALUES (1, 'Legacy', 'Summary', '2026-11-29', 0, 'Author', 'ALL', 'https://shikimori.one/forum/news/1', 'https://www.youtube.com/watch?v=abc123', 1)"
                        )
                    }
                    override fun onUpgrade(db: androidx.sqlite.db.SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
                })
                .build()
        )
        try {
            val database = helper.writableDatabase
            DatabaseModule.MIGRATION_16_17.migrate(database)
            val cursor = database.query("SELECT id, videoUrl, videoUrlsJson FROM news_articles")
            try {
                assertEquals(1, cursor.count)
                assertTrue(cursor.moveToFirst())
                assertEquals(1, cursor.getInt(cursor.getColumnIndexOrThrow("id")))
                assertEquals("https://www.youtube.com/watch?v=abc123", cursor.getString(cursor.getColumnIndexOrThrow("videoUrl")))
                assertNull(cursor.getString(cursor.getColumnIndexOrThrow("videoUrlsJson")))
            } finally {
                cursor.close()
            }
        } finally {
            helper.close()
            context.deleteDatabase(name)
        }
    }
}
