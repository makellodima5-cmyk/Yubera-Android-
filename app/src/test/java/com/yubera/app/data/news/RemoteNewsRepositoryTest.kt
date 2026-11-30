package com.yubera.app.data.news

import com.yubera.app.core.database.dao.NewsBookmarkDao
import com.yubera.app.core.database.dao.NewsDao
import com.yubera.app.core.database.entity.NewsArticleEntity
import com.yubera.app.core.database.entity.NewsBookmarkEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RemoteNewsRepositoryTest {
    @Test
    fun feedRefreshClearsStaleVideosWhenUpdatedBodyHasNone() = runBlocking {
        val cached = NewsArticleEntity(
            id = 20L, title = "Old", summary = "Old", createdAt = "2026-11-28",
            commentsCount = 0, authorName = "Author", linkedTitle = null, category = "ALL",
            sourceUrl = "https://shikimori.one/forum/news/20",
            videoUrl = "https://www.youtube.com/watch?v=abc123",
            videoUrlsJson = """["https://www.youtube.com/watch?v=abc123"]""",
            feedFetchedAtEpochMillis = 1L, isInFeed = true
        )
        val api = FakeNewsApi().apply {
            feedItems = listOf(ShikimoriTopicDto(20L, "Updated without video", body = "<p>No video in this updated story</p>", createdAt = "2026-11-29"))
        }
        val dao = FakeNewsDao(cached)
        RemoteNewsRepository(api, dao, FakeBookmarkDao()).refresh(force = true)
        assertNull(dao.article.value?.videoUrl)
        assertNull(dao.article.value?.videoUrlsJson)
    }

    @Test
    fun feedCacheStoresAllDistinctVideoLinks() = runBlocking {
        val body = """
            <p>Videos:</p>
            <a href="https://www.youtube.com/watch?v=abc123">First</a>
            <a href="https://youtu.be/def456">Second</a>
            <a href="https://www.youtube.com/embed/abc123">Duplicate first</a>
        """.trimIndent()
        val api = FakeNewsApi().apply {
            feedItems = listOf(ShikimoriTopicDto(19L, "Multiple videos", body = body, createdAt = "2026-11-29"))
        }
        val dao = FakeNewsDao(null)
        RemoteNewsRepository(api, dao, FakeBookmarkDao()).refresh(force = true)
        assertEquals(
            """["https://www.youtube.com/watch?v=abc123","https://www.youtube.com/watch?v=def456"]""",
            dao.article.value?.videoUrlsJson
        )
        assertEquals("https://www.youtube.com/watch?v=abc123", dao.article.value?.videoUrl)
    }

    @Test
    fun feedSummaryIsCappedToCompactLength() = runBlocking {
        val api = FakeNewsApi().apply {
            feedItems = listOf(ShikimoriTopicDto(8L, "Compact news summary", body = "Summary text ".repeat(100), createdAt = "2026-11-28"))
        }
        val dao = FakeNewsDao(null)
        RemoteNewsRepository(api, dao, FakeBookmarkDao()).refresh(force = true)
        assertEquals(RemoteNewsRepository.MAX_SUMMARY, dao.article.value?.summary?.length)
        assertNull(dao.article.value?.bodyText)
    }

    @Test
    fun htmlSummaryIsDecodedAndActiveContentIsRemovedWithoutAndroidRuntime() = runBlocking {
        val api = FakeNewsApi().apply {
            feedItems = listOf(ShikimoriTopicDto(
                id = 10L,
                topicTitle = "HTML summary",
                body = "<p>A &amp; B&nbsp;&#8212; C</p><script>alert('x')</script><style>.x{}</style><p>D &lt; E</p>",
                createdAt = "2026-11-28"
            ))
        }
        val dao = FakeNewsDao(null)
        RemoteNewsRepository(api, dao, FakeBookmarkDao()).refresh(force = true)
        assertEquals("A & B — C D < E", dao.article.value?.summary)
    }

    @Test
    fun safeHttpsAnchorLinksSurviveHtmlNormalization() {
        val normalized = cleanNewsHtmlText(
            """<p>Watch <a href="https://video.example/watch?id=7&amp;source=news">the official trailer</a></p>"""
        )
        assertEquals(
            "Watch the official trailer (https://video.example/watch?id=7&source=news)",
            normalized
        )
        assertEquals(
            listOf("https://video.example/watch?id=7&source=news"),
            extractNewsLinks(normalized)
        )
    }

    @Test
    fun unsafeAnchorSchemesAreNotPreservedAsExternalLinks() {
        val normalized = cleanNewsHtmlText(
            """<p><a href="javascript:alert(1)">unsafe script</a> <a href="http://plain.example">plain http</a></p>"""
        )
        assertEquals("unsafe script plain http", normalized)
        assertTrue(extractNewsLinks(normalized).isEmpty())
        assertTrue(!isSafeNewsLink("https://user:pass@example.com/path"))
        assertTrue(!isSafeNewsLink("https://example.com:8080/path"))
        assertTrue(!isSafeNewsLink("http://example.com/path"))
    }

    @Test
    fun bookmarkPersistsCachedSummaryAndRefreshesFullArticleWhenAvailable() = runBlocking {
        val api = FakeNewsApi().apply {
            feedItems = listOf(ShikimoriTopicDto(91L, "Offline story", body = "Compact teaser"))
        }
        val dao = FakeNewsDao(null)
        val bookmarks = RecordingBookmarkDao()
        val repository = RemoteNewsRepository(api, dao, bookmarks)
        repository.refresh(force = true)

        repository.setBookmarked(91L, true)

        assertEquals(1, api.articleCalls)
        assertEquals("Remote topic", dao.article.value?.title)
        assertEquals(91L, bookmarks.savedId)
        assertTrue(!dao.article.value?.bodyText.isNullOrBlank())
    }

    @Test
    fun bookmarkIsSavedWithCachedTeaserWhenFullArticleCannotBeFetched() = runBlocking {
        val api = FakeNewsApi().apply {
            feedItems = listOf(ShikimoriTopicDto(92L, "Offline story", body = "Compact teaser"))
            failArticle = true
        }
        val dao = FakeNewsDao(null)
        val bookmarks = RecordingBookmarkDao()
        val repository = RemoteNewsRepository(api, dao, bookmarks)
        repository.refresh(force = true)

        repository.setBookmarked(92L, true)

        assertEquals(92L, bookmarks.savedId)
        assertEquals("Compact teaser", dao.article.value?.summary)
        assertNull(dao.article.value?.bodyText)
        assertTrue(dao.article.value?.isInFeed == true)
    }

    @Test
    fun removingBookmarkDeletesBookmarkOnlyCacheButKeepsFeedArticle() = runBlocking {
        val bookmarkOnly = NewsArticleEntity(
            id = 301L, title = "Saved only", summary = "Summary", createdAt = "2026-11-28",
            commentsCount = 0, authorName = "Author", linkedTitle = null, category = "ALL",
            sourceUrl = "https://shikimori.one/forum/news/301", bodyText = "Offline body", isInFeed = false
        )
        val feedArticle = bookmarkOnly.copy(id = 302L, title = "Feed item", sourceUrl = "https://shikimori.one/forum/news/302", isInFeed = true)
        val api = FakeNewsApi()
        val bookmarkOnlyDao = FakeNewsDao(bookmarkOnly)
        val feedDao = FakeNewsDao(feedArticle)
        val bookmarkOnlyRepository = RemoteNewsRepository(api, bookmarkOnlyDao, RecordingBookmarkDao())
        val feedRepository = RemoteNewsRepository(api, feedDao, RecordingBookmarkDao())

        bookmarkOnlyRepository.setBookmarked(301L, false)
        feedRepository.setBookmarked(302L, false)

        assertNull(bookmarkOnlyDao.article.value)
        assertEquals(302L, feedDao.article.value?.id)
        assertTrue(feedDao.article.value?.isInFeed == true)
    }

    @Test
    fun concurrentArticleRefreshesFetchFullTextOnlyOnce() = runBlocking {
        val api = FakeNewsApi()
        val dao = FakeNewsDao(null)
        val repository = RemoteNewsRepository(api, dao, FakeBookmarkDao())

        kotlinx.coroutines.coroutineScope {
            launch { repository.refreshArticle(55L) }
            launch { repository.refreshArticle(55L) }
        }

        assertEquals(1, api.articleCalls)
        assertTrue(!dao.article.value?.bodyText.isNullOrBlank())
    }

    @Test
    fun freshCachedFullArticleDoesNotFetchAgain() = runBlocking {
        val now = System.currentTimeMillis()
        val cached = NewsArticleEntity(
            id = 42L, title = "Cached news", summary = "Cached summary", createdAt = "2026-11-28",
            commentsCount = 4, authorName = "Author", linkedTitle = "Anime", category = "INDUSTRY",
            sourceUrl = "https://shikimori.one/forum/news/42", bodyText = "Saved full article text",
            linkedAnimeId = 123L, lastFetchedAtEpochMillis = now
        )
        val api = FakeNewsApi()
        val dao = FakeNewsDao(cached)
        RemoteNewsRepository(api, dao, FakeBookmarkDao()).refreshArticle(42L)
        assertEquals(0, api.articleCalls)
        assertEquals("Saved full article text", dao.article.value?.bodyText)
    }

    @Test
    fun feedRefreshDoesNotResetFullArticleCacheAge() = runBlocking {
        val fetchedAt = System.currentTimeMillis() - RemoteNewsRepository.ARTICLE_TTL - 1_000L
        val cached = NewsArticleEntity(
            id = 9L, title = "Old title", summary = "Old summary", createdAt = "2026-11-28",
            commentsCount = 1, authorName = "Author", linkedTitle = null, category = "ALL",
            sourceUrl = "https://shikimori.one/forum/news/9", bodyText = "Previously fetched article body",
            lastFetchedAtEpochMillis = fetchedAt, feedFetchedAtEpochMillis = fetchedAt
        )
        val api = FakeNewsApi().apply {
            feedItems = listOf(ShikimoriTopicDto(9L, "Updated feed title", body = "Feed snippet", createdAt = "2026-11-28"))
        }
        val dao = FakeNewsDao(cached)
        RemoteNewsRepository(api, dao, FakeBookmarkDao()).refresh(force = true)
        assertEquals("Previously fetched article body", dao.article.value?.bodyText)
        assertEquals(fetchedAt, dao.article.value?.lastFetchedAtEpochMillis)
        assertTrue((dao.article.value?.feedFetchedAtEpochMillis ?: 0L) > fetchedAt)
    }

    @Test
    fun feedRefreshKeepsFullArticleBodyOutOfFeedCache() = runBlocking {
        val nowForTest = System.currentTimeMillis()
        val api = FakeNewsApi().apply {
            feedItems = listOf(ShikimoriTopicDto(
                id = 7L,
                topicTitle = "Studio announced a new anime project",
                body = "<p>Detailed article body that should not be stored in the feed cache.</p>",
                createdAt = "2026-11-28"
            ))
        }
        val dao = FakeNewsDao(null)
        RemoteNewsRepository(api, dao, FakeBookmarkDao()).refresh(force = true)
        assertEquals("Detailed article body that should not be stored in the feed cache.", dao.article.value?.summary)
        assertNull("Full body should be fetched and stored only when the user opens the article", dao.article.value?.bodyText)
        assertTrue((dao.article.value?.feedFetchedAtEpochMillis ?: 0L) >= nowForTest - 2_000L)
        assertTrue((dao.article.value?.feedFetchedAtEpochMillis ?: Long.MAX_VALUE) <= nowForTest + 2_000L)
    }

    @Test
    fun linkedAnimePosterIsUsedWhenArticleHasNoInlineImage() = runBlocking {
        val api = FakeNewsApi().apply {
            feedItems = listOf(
                ShikimoriTopicDto(
                    id = 211L,
                    topicTitle = "News about linked anime",
                    body = "A short news summary",
                    linked = ShikimoriLinkedDto(
                        id = 77L,
                        name = "Linked anime",
                        image = ShikimoriImageDto(
                            preview = "https://shikimori.one/system/animes/77/preview.webp"
                        )
                    ),
                    createdAt = "2026-11-30"
                )
            )
        }
        val dao = FakeNewsDao(null)

        RemoteNewsRepository(api, dao, FakeBookmarkDao()).refresh(force = true)

        assertEquals(
            "https://shikimori.one/system/animes/77/preview.webp",
            dao.article.value?.imageUrl
        )
    }

    @Test
    fun feedRefreshExtractsImageAndTrailerFromHtmlFooter() = runBlocking {
        val footer = """
            <div class="b-shiki_wall">
              <div class="b-video youtube">
                <a class="video-link" data-href="https://youtube.com/embed/abc123" href="https://youtu.be/abc123"></a>
              </div>
              <a href="https://shikimori.io/system/user_images_h/original/image.jpg">
                <img src="https://shikimori.io/system/user_images_h/preview/image.jpg">
              </a>
            </div>
        """.trimIndent()
        val api = FakeNewsApi().apply {
            feedItems = listOf(
                ShikimoriTopicDto(
                    id = 21L,
                    topicTitle = "News with media",
                    body = "News summary",
                    htmlFooter = footer,
                    createdAt = "2026-11-30"
                )
            )
        }
        val dao = FakeNewsDao(null)

        RemoteNewsRepository(api, dao, FakeBookmarkDao()).refresh(force = true)

        assertEquals(
            "https://shikimori.io/system/user_images_h/preview/image.jpg",
            dao.article.value?.imageUrl
        )
        assertEquals("https://www.youtube.com/watch?v=abc123", dao.article.value?.videoUrl)
        assertEquals(
            """["https://www.youtube.com/watch?v=abc123"]""",
            dao.article.value?.videoUrlsJson
        )
    }

}

private class FakeNewsApi : ShikimoriNewsApi {
    var articleCalls = 0
    var failArticle = false
    var feedItems: List<ShikimoriTopicDto> = emptyList()
    override suspend fun getNews(forum: String, type: String, page: Int, limit: Int) = if (page == 1) feedItems else emptyList()
    override suspend fun getTopic(id: Long): ShikimoriTopicDto {
        articleCalls++
        delay(10)
        check(!failArticle) { "Simulated offline failure" }
        return ShikimoriTopicDto(id = id, topicTitle = "Remote topic", body = "<p>Full saved article $id</p>")
    }
}

private class FakeNewsDao(initial: NewsArticleEntity?) : NewsDao {
    val article = MutableStateFlow(initial)
    override fun observeFeed(): Flow<List<NewsArticleEntity>> = flowOf(article.value?.let(::listOf).orEmpty())
    override fun observeBookmarked(): Flow<List<NewsArticleEntity>> = flowOf(emptyList())
    override fun observeAll(): Flow<List<NewsArticleEntity>> = article.map { it?.let(::listOf).orEmpty() }
    override suspend fun getById(id: Long): NewsArticleEntity? = article.value?.takeIf { it.id == id }
    override suspend fun getLastFetchTime(): Long? = article.value?.feedFetchedAtEpochMillis
    override suspend fun insertAll(items: List<NewsArticleEntity>) { article.value = items.firstOrNull() }
    override suspend fun upsert(item: NewsArticleEntity) { article.value = item }
    override suspend fun markOutsideFeed(currentFeedIds: List<Long>) {
        article.value = article.value?.let { row -> if (row.id !in currentFeedIds) row.copy(isInFeed = false) else row }
    }
    override suspend fun deleteUnbookmarkedOutsideFeed(currentFeedIds: List<Long>) {
        if (article.value?.id !in currentFeedIds) article.value = null
    }
    override suspend fun deleteIfNotInFeedOrBookmarked(articleId: Long) {
        article.value = article.value?.takeIf { it.id != articleId || it.isInFeed }
    }
}

private class FakeBookmarkDao : NewsBookmarkDao {
    override fun observeBookmarkedIds(): Flow<List<Long>> = flowOf(emptyList())
    override suspend fun save(bookmark: NewsBookmarkEntity) { }
    override suspend fun remove(articleId: Long) { }
}

private class RecordingBookmarkDao : NewsBookmarkDao {
    var savedId: Long? = null
    override fun observeBookmarkedIds(): Flow<List<Long>> = flowOf(savedId?.let(::listOf).orEmpty())
    override suspend fun save(bookmark: NewsBookmarkEntity) { savedId = bookmark.articleId }
    override suspend fun remove(articleId: Long) { savedId = null }
}
