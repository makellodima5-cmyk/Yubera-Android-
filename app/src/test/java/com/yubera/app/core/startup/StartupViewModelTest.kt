package com.yubera.app.core.startup

import com.yubera.app.core.session.SessionStateProvider
import com.yubera.app.core.catalog.AnimeCatalogItem
import com.yubera.app.core.catalog.CatalogRepository
import com.yubera.app.core.database.entity.NewsArticleEntity
import com.yubera.app.core.news.NewsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class StartupViewModelTest {

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun keepsStartupVisibleUntilInitializationCompletes() = runBlocking {
        val sessionProvider = DeferredSessionStateProvider()
        val viewModel = StartupViewModel(startupCoordinator(sessionProvider))

        assertEquals(StartupUiState.Initializing, viewModel.uiState.value)
        assertEquals(1, sessionProvider.readCount)

        sessionProvider.result.complete(false)

        assertEquals(
            StartupUiState.Ready(StartupDestination.SignIn),
            viewModel.uiState.value
        )
    }

    @Test
    fun splashCompletionIsRetainedByTheActivityViewModel() = runBlocking {
        val viewModel = StartupViewModel(startupCoordinator(FailingSessionStateProvider()))
        assertEquals(false, viewModel.isSplashCompleted())
        viewModel.markSplashCompleted()
        assertEquals(true, viewModel.isSplashCompleted())
    }

    @Test
    fun exposesRetryableFailureWhenInitializationThrows() = runBlocking {
        val viewModel = StartupViewModel(
            startupCoordinator(FailingSessionStateProvider())
        )

        assertEquals(StartupUiState.Failed(retryable = true), viewModel.uiState.value)
    }


    private fun startupCoordinator(sessionProvider: SessionStateProvider) =
        StartupCoordinator(sessionProvider, FakeCatalogRepository(), FakeNewsRepository())

    private class FakeNewsRepository : NewsRepository {
        override fun observeNews(): Flow<List<NewsArticleEntity>> = flowOf(emptyList())
        override fun observeBookmarkedNews(): Flow<List<NewsArticleEntity>> = flowOf(emptyList())
        override fun observeBookmarkedIds(): Flow<List<Long>> = flowOf(emptyList())
        override fun observeNewsArticle(articleId: Long): Flow<NewsArticleEntity?> = flowOf(null)
        override suspend fun setBookmarked(articleId: Long, bookmarked: Boolean) = Unit
        override suspend fun refresh(force: Boolean) = Unit
        override suspend fun refreshArticle(articleId: Long) = Unit
    }

    private class FakeCatalogRepository : CatalogRepository {
        override fun observeCatalog(): Flow<List<AnimeCatalogItem>> = flowOf(
            listOf(
                AnimeCatalogItem(
                    id = "test", title = "Test", englishTitle = null, originalTitle = "Test", year = 2026,
                    episodes = 1, rating = 8.0, genres = emptyList(), status = "ongoing", description = "",
                    posterUrl = null, bannerUrl = null, kind = "TV", ageRating = null, nextEpisodeAt = null,
                    episodesAired = null, airedOn = null, studios = emptyList(), youtubeTrailerId = null,
                    kodikAvailable = true
                )
            )
        )
        override fun observeAnime(animeId: String): Flow<AnimeCatalogItem?> = flowOf(null)
        override suspend fun refresh() = Unit
        override suspend fun refreshIfStale() = Unit
    }

    private class DeferredSessionStateProvider : SessionStateProvider {
        val result = CompletableDeferred<Boolean>()
        var readCount: Int = 0
            private set

        override suspend fun hasRestorableSession(): Boolean {
            readCount += 1
            return result.await()
        }
    }

    private class FailingSessionStateProvider : SessionStateProvider {
        override suspend fun hasRestorableSession(): Boolean {
            error("Session storage unavailable")
        }
    }
}
