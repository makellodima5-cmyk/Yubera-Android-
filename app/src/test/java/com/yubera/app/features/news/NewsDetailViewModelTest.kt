package com.yubera.app.features.news

import androidx.lifecycle.SavedStateHandle
import com.yubera.app.core.database.entity.NewsArticleEntity
import com.yubera.app.core.news.NewsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class NewsDetailViewModelTest {
    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun bookmarkFailureIsReportedInsteadOfEscapingViewModelScope() = runBlocking {
        val repository = FakeNewsRepository().apply { failBookmark = true }
        val viewModel = NewsDetailViewModel(SavedStateHandle(mapOf("articleId" to "42")), repository)

        viewModel.toggleBookmark()

        val state = viewModel.uiState.first {
            it.error == "Не удалось сохранить закладку. Попробуйте снова."
        }
        assertEquals(
            "Не удалось сохранить закладку. Попробуйте снова.",
            state.error
        )
        assertTrue(repository.bookmarkedIds.value.isEmpty())
    }

    @Test
    fun successfulBookmarkUpdatesStateAndClearsPreviousError() = runBlocking {
        val repository = FakeNewsRepository()
        val viewModel = NewsDetailViewModel(SavedStateHandle(mapOf("articleId" to "42")), repository)

        viewModel.toggleBookmark()

        val state = viewModel.uiState.first { it.isBookmarked }
        assertTrue(state.isBookmarked)
        assertEquals(null, state.error)
    }

    private class FakeNewsRepository : NewsRepository {
        val bookmarkedIds = MutableStateFlow<List<Long>>(emptyList())
        var failBookmark = false

        override fun observeNews(): Flow<List<NewsArticleEntity>> = flowOf(emptyList())
        override fun observeBookmarkedNews(): Flow<List<NewsArticleEntity>> = flowOf(emptyList())
        override fun observeBookmarkedIds(): Flow<List<Long>> = bookmarkedIds
        override fun observeNewsArticle(articleId: Long): Flow<NewsArticleEntity?> = flowOf(article(articleId))
        override suspend fun setBookmarked(articleId: Long, bookmarked: Boolean) {
            if (failBookmark) error("Simulated offline bookmark failure")
            bookmarkedIds.value = if (bookmarked) listOf(articleId) else emptyList()
        }
        override suspend fun refresh(force: Boolean) = Unit
        override suspend fun refreshArticle(articleId: Long) = Unit

        private fun article(id: Long) = NewsArticleEntity(
            id = id,
            title = "News",
            summary = "Summary",
            createdAt = "2026-11-29",
            commentsCount = 0,
            authorName = "Author",
            linkedTitle = null,
            category = "ALL",
            sourceUrl = "https://shikimori.one/forum/news/$id"
        )
    }

    @Test
    fun pendingBookmarkOverridesSupportBothAddingAndRemoving() {
        assertEquals(setOf(1L, 2L), resolveBookmarkedIds(setOf(1L), mapOf(2L to true)))
        assertEquals(setOf(2L), resolveBookmarkedIds(setOf(1L, 2L), mapOf(1L to false)))
        assertEquals(setOf(2L), resolveBookmarkedIds(setOf(1L), mapOf(1L to false, 2L to true)))
    }
}
