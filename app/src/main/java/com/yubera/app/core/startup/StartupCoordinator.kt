package com.yubera.app.core.startup

import com.yubera.app.core.session.SessionStateProvider
import com.yubera.app.core.catalog.CatalogRepository
import com.yubera.app.core.news.NewsRepository
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.supervisorScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Resolves the first app destination from the currently available session state.
 *
 * Authenticated users wait for the catalogue and news caches to be ready before
 * entering the app. Unauthenticated users go straight to sign-in and do not wait
 * for content that is unavailable to them until they authenticate.
 */
class StartupCoordinator @Inject constructor(
    private val sessionStateProvider: SessionStateProvider,
    private val catalogRepository: CatalogRepository,
    private val newsRepository: NewsRepository
) {
    suspend fun initialize(): StartupDestination {
        val hasSession = withTimeoutOrNull(SESSION_RESTORE_TIMEOUT_MS) {
            sessionStateProvider.hasRestorableSession()
        } ?: false

        if (!hasSession) return StartupDestination.SignIn

        supervisorScope {
            val news = async {
                try {
                    withTimeout(NEWS_WARMUP_TIMEOUT_MS) {
                        newsRepository.refresh(force = false)
                    }
                } catch (cancelled: CancellationException) {
                    if (cancelled !is TimeoutCancellationException) throw cancelled
                } catch (_: Exception) {
                    // News is a secondary tab; cached content remains usable if refresh fails.
                }
            }
            val catalog = async {
                val cachedCatalog = withTimeoutOrNull(CATALOG_CACHE_READ_TIMEOUT_MS) {
                    catalogRepository.observeCatalog().first()
                }
                if (!cachedCatalog.isNullOrEmpty()) {
                    // A populated Room cache is already safe to show. Refresh it during
                    // the splash, but don't hold an offline returning user for 20 seconds.
                    try {
                        withTimeout(CACHED_CATALOG_REFRESH_TIMEOUT_MS) {
                            catalogRepository.refreshIfStale()
                        }
                    } catch (cancelled: CancellationException) {
                        if (cancelled !is TimeoutCancellationException) throw cancelled
                    } catch (_: Exception) {
                        // Keep the cached catalogue available offline.
                    }
                } else {
                    withTimeout(CATALOG_WARMUP_TIMEOUT_MS) {
                        catalogRepository.refreshIfStale()
                    }
                    val loadedCatalog = withTimeoutOrNull(CATALOG_CACHE_READ_TIMEOUT_MS) {
                        catalogRepository.observeCatalog().first { it.isNotEmpty() }
                    }
                    if (loadedCatalog.isNullOrEmpty()) throw IllegalStateException("Каталог не загружен.")
                }
            }
            catalog.await()
            news.await()
        }
        return StartupDestination.Home
    }

    companion object {
        const val SESSION_RESTORE_TIMEOUT_MS = 8_000L
        const val CATALOG_WARMUP_TIMEOUT_MS = 20_000L
        const val CATALOG_CACHE_READ_TIMEOUT_MS = 2_000L
        const val CACHED_CATALOG_REFRESH_TIMEOUT_MS = 5_000L
        const val NEWS_WARMUP_TIMEOUT_MS = 5_000L
    }
}
