package com.yubera.app.core.database

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.yubera.app.core.database.entity.NewsArticleEntity
import com.yubera.app.core.database.entity.NewsBookmarkEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

@RunWith(AndroidJUnit4::class)
class NewsFeedMembershipDaoTest {
    @Test
    fun unbookmarkDeletesDetailOnlyRowButRetainsFeedCacheRow() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val database = Room.inMemoryDatabaseBuilder(context, YuberaDatabase::class.java).build()
        try {
            val newsDao = database.newsDao()
            val bookmarks = database.newsBookmarkDao()
            val feed = article(1L, isInFeed = true)
            val bookmarkOnly = article(2L, isInFeed = true)
            newsDao.upsert(feed)
            newsDao.upsert(bookmarkOnly)
            bookmarks.save(NewsBookmarkEntity(articleId = 2L, savedAtEpochMillis = 100L))

            newsDao.replaceFeed(listOf(feed))

            assertTrue(newsDao.getById(1L)?.isInFeed == true)
            assertTrue(newsDao.getById(2L)?.isInFeed == false)
            assertEquals(listOf(1L), newsDao.observeFeed().first().map { it.id })
            assertEquals(100L, newsDao.getLastFetchTime())
            assertEquals(listOf(2L), bookmarks.observeBookmarkedIds().first())

            bookmarks.remove(2L)
            newsDao.deleteIfNotInFeedOrBookmarked(2L)
            assertNull(newsDao.getById(2L))

            bookmarks.save(NewsBookmarkEntity(articleId = 1L, savedAtEpochMillis = 200L))
            bookmarks.remove(1L)
            newsDao.deleteIfNotInFeedOrBookmarked(1L)
            assertEquals(1L, newsDao.getById(1L)?.id)
            assertTrue(newsDao.getById(1L)?.isInFeed == true)
        } finally {
            database.close()
        }
    }

    private fun article(id: Long, isInFeed: Boolean) = NewsArticleEntity(
        id = id,
        title = "Article $id",
        summary = "Summary",
        createdAt = "2026-11-28",
        commentsCount = 0,
        authorName = "Author",
        linkedTitle = null,
        category = "ALL",
        sourceUrl = "https://shikimori.one/forum/news/$id",
        bodyText = "Offline body",
        feedFetchedAtEpochMillis = if (isInFeed) 100L else null,
        isInFeed = isInFeed
    )
}
