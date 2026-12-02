package com.yubera.app.core.startup

import com.yubera.app.core.session.SessionStateProvider
import com.yubera.app.core.catalog.CatalogRepository
import com.yubera.app.core.catalog.AnimeCatalogItem
import com.yubera.app.core.news.NewsRepository
import com.yubera.app.core.database.entity.NewsArticleEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class StartupCoordinatorTest {

    @Test
    fun initializeRoutesToHomeWhenSessionCanBeRestored() = runTest {
        val sessionProvider = FakeSessionStateProvider(hasSession = true)
        val coordinator = StartupCoordinator(sessionProvider, FakeCatalogRepository(), FakeNewsRepository())

        val destination = coordinator.initialize()

        assertEquals(StartupDestination.Home, destination)
        assertEquals(1, sessionProvider.readCount)
    }

    @Test
    fun initializeRoutesToSignInWhenNoSessionCanBeRestored() = runTest {
        val sessionProvider = FakeSessionStateProvider(hasSession = false)
        val coordinator = StartupCoordinator(sessionProvider, FakeCatalogRepository(), FakeNewsRepository())

        val destination = coordinator.initialize()

        assertEquals(StartupDestination.SignIn, destination)
        assertEquals(1, sessionProvider.readCount)
    }

    @Test
    fun unauthenticatedStartupDoesNotWaitForContentWarmup() = runTest {
        val catalog = FakeCatalogRepository()
        val news = FakeNewsRepository()
        val coordinator = StartupCoordinator(FakeSessionStateProvider(hasSession = false), catalog, news)

        val destination = coordinator.initialize()

        assertEquals(StartupDestination.SignIn, destination)
        assertEquals(0, catalog.refreshCount)
        assertEquals(0, news.refreshCount)
    }

    @Test
    fun initializeFallsBackToSignInWhenSessionRestoreTimesOut() = runTest {
        val sessionProvider = SlowSessionStateProvider()
        val coordinator = StartupCoordinator(sessionProvider, FakeCatalogRepository(), FakeNewsRepository())

        val destination = coordinator.initialize()

        assertEquals(StartupDestination.SignIn, destination)
    }

    private class FakeNewsRepository : NewsRepository {
        var refreshCount = 0
            private set
        override fun observeNews(): Flow<List<NewsArticleEntity>> = flowOf(emptyList())
        override fun observeBookmarkedNews(): Flow<List<NewsArticleEntity>> = flowOf(emptyList())
        override fun observeBookmarkedIds(): Flow<List<Long>> = flowOf(emptyList())
        override fun observeNewsArticle(articleId: Long): Flow<NewsArticleEntity?> = flowOf(null)
        override suspend fun setBookmarked(articleId: Long, bookmarked: Boolean) = Unit
        override suspend fun refresh(force: Boolean) { refreshCount += 1 }
        override suspend fun refreshArticle(articleId: Long) = Unit
    }

    private class FakeCatalogRepository : CatalogRepository {
        var refreshCount = 0
            private set
        override fun observeCatalog(): Flow<List<AnimeCatalogItem>> = flowOf(listOf(
            AnimeCatalogItem(
                id = "test", title = "Test", englishTitle = null, originalTitle = "Test", year = 2026,
                episodes = 1, rating = 8.0, genres = emptyList(), status = "ongoing", description = "",
                posterUrl = null, bannerUrl = null, kind = "TV", ageRating = null, nextEpisodeAt = null,
                episodesAired = null, airedOn = null, studios = emptyList(), youtubeTrailerId = null,
                kodikAvailable = true
            )
        ))
        override fun observeAnime(animeId: String): Flow<AnimeCatalogItem?> = flowOf(null)
        override suspend fun refresh() = Unit
        override suspend fun refreshIfStale() { refreshCount += 1 }
    }

    private class SlowSessionStateProvider : SessionStateProvider {
        override suspend fun hasRestorableSession(): Boolean {
            delay(StartupCoordinator.SESSION_RESTORE_TIMEOUT_MS + 1_000L)
            return true
        }
    }

    private class FakeSessionStateProvider(
        private val hasSession: Boolean
    ) : SessionStateProvider {
        var readCount: Int = 0
            private set

        override suspend fun hasRestorableSession(): Boolean {
            readCount += 1
            return hasSession
        }
    }
}
