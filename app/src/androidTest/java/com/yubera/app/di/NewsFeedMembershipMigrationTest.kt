package com.yubera.app.di

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NewsFeedMembershipMigrationTest {
    @Test
    fun migration15To16MarksPreviouslyFeedFetchedRowsAndLeavesDetailOnlyRowsFalse() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val name = "news_feed_membership_15_16_test.db"
        context.deleteDatabase(name)
        val helper = FrameworkSQLiteOpenHelperFactory().create(
            SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(name)
                .callback(object : SupportSQLiteOpenHelper.Callback(15) {
                    override fun onCreate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                        db.execSQL(
                            "CREATE TABLE news_articles (id INTEGER NOT NULL, title TEXT NOT NULL, summary TEXT NOT NULL, " +
                                "createdAt TEXT NOT NULL, commentsCount INTEGER NOT NULL, authorName TEXT NOT NULL, " +
                                "linkedTitle TEXT, category TEXT NOT NULL, sourceUrl TEXT NOT NULL, imageUrl TEXT, " +
                                "videoUrl TEXT, bodyText TEXT, linkedAnimeId INTEGER, lastFetchedAtEpochMillis INTEGER, " +
                                "feedFetchedAtEpochMillis INTEGER, PRIMARY KEY(id))"
                        )
                        db.execSQL(
                            "INSERT INTO news_articles (id, title, summary, createdAt, commentsCount, authorName, category, sourceUrl, feedFetchedAtEpochMillis) " +
                                "VALUES (1, 'Feed', 'Summary', '2026-11-28', 0, 'Author', 'ALL', 'https://shikimori.one/forum/news/1', 123)"
                        )
                        db.execSQL(
                            "INSERT INTO news_articles (id, title, summary, createdAt, commentsCount, authorName, category, sourceUrl) " +
                                "VALUES (2, 'Detail only', 'Summary', '2026-11-28', 0, 'Author', 'ALL', 'https://shikimori.one/forum/news/2')"
                        )
                        db.execSQL("CREATE TABLE news_bookmarks (articleId INTEGER NOT NULL, savedAtEpochMillis INTEGER NOT NULL, PRIMARY KEY(articleId))")
                    }

                    override fun onUpgrade(db: androidx.sqlite.db.SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
                })
                .build()
        )
        try {
            val database = helper.writableDatabase
            DatabaseModule.MIGRATION_15_16.migrate(database)
            val cursor = database.query("SELECT id, isInFeed FROM news_articles ORDER BY id")
            try {
                assertEquals(2, cursor.count)
                assertTrue(cursor.moveToFirst())
                assertEquals(1, cursor.getInt(cursor.getColumnIndexOrThrow("isInFeed")))
                assertTrue(cursor.moveToNext())
                assertEquals(0, cursor.getInt(cursor.getColumnIndexOrThrow("isInFeed")))
            } finally {
                cursor.close()
            }
        } finally {
            helper.close()
            context.deleteDatabase(name)
        }
    }
}
