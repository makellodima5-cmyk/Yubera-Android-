package com.yubera.app.features.notifications

import android.app.NotificationManager
import android.content.Context
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.work.ListenableWorker
import androidx.work.WorkerFactory
import androidx.work.testing.TestListenableWorkerBuilder
import androidx.room.Room
import com.yubera.app.core.database.YuberaDatabase
import com.yubera.app.core.database.entity.AnimeSubscriptionEntity
import com.yubera.app.core.database.entity.CatalogAnimeEntity
import com.yubera.app.core.player.KodikEpisode
import com.yubera.app.core.player.KodikRepository
import com.yubera.app.core.player.KodikSource
import com.yubera.app.core.session.ActiveAccountStore
import com.yubera.app.core.session.PendingNativeAuth
import com.yubera.app.core.session.SecureTokenStore
import com.yubera.app.data.news.ShikimoriAnimeUpdate
import com.yubera.app.data.news.ShikimoriEpisodeUpdatesApi
import com.yubera.app.data.news.ShikimoriGraphQlData
import com.yubera.app.data.news.ShikimoriGraphQlRequest
import com.yubera.app.data.news.ShikimoriGraphQlResponse
import com.yubera.app.data.settings.ThemeMode
import com.yubera.app.data.settings.UserSettings
import com.yubera.app.data.settings.UserSettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class EpisodeNotificationWorkerIntegrationTest {
    private val accountId = "account-worker-test"
    private val animeId = "42"

    @Test
    fun workerPersistsAndMarksDeliveredOnlyAfterAndroidAcceptsNotification() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val database = Room.inMemoryDatabaseBuilder(context, YuberaDatabase::class.java).build()
        try {
            val notificationDao = database.animeEpisodeNotificationDao()
            val subscriptionDao = database.animeSubscriptionDao()
            val catalogDao = database.catalogDao()
            seed(database, subscriptionNotificationsEnabled = true)

            val runtime = FakeRuntime(
                dependencies = dependencies(subscriptionDao, notificationDao, catalogDao),
                acceptsNotification = true
            )
            val worker = buildWorker(context, runtime)
            val result = worker.doWork()

            assertEquals(ListenableWorker.Result.success()::class, result::class)
            assertEquals(listOf(2), runtime.deliveredEpisodes)
            val persisted = notificationDao.getByEpisode(accountId, animeId, 2)
            assertNotNull(persisted)
            assertNotNull(persisted?.deliveredAtEpochMillis)
            assertEquals(2, subscriptionDao.getByAnimeId(accountId, animeId)?.lastKnownEpisodesAired)
        } finally {
            database.close()
        }
    }

    @Test
    fun rejectedAndroidDeliveryRetriesAndDoesNotAdvanceSubscriptionWatermark() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val database = Room.inMemoryDatabaseBuilder(context, YuberaDatabase::class.java).build()
        try {
            val notificationDao = database.animeEpisodeNotificationDao()
            val subscriptionDao = database.animeSubscriptionDao()
            val catalogDao = database.catalogDao()
            seed(database, subscriptionNotificationsEnabled = true)

            val runtime = FakeRuntime(
                dependencies = dependencies(subscriptionDao, notificationDao, catalogDao),
                acceptsNotification = false
            )
            val worker = buildWorker(context, runtime)
            val result = worker.doWork()

            assertEquals(ListenableWorker.Result.retry()::class, result::class)
            val persisted = notificationDao.getByEpisode(accountId, animeId, 2)
            assertNotNull(persisted)
            assertNull(persisted?.deliveredAtEpochMillis)
            assertEquals(1, subscriptionDao.getByAnimeId(accountId, animeId)?.lastKnownEpisodesAired)
        } finally {
            database.close()
        }
    }

    private suspend fun seed(database: YuberaDatabase, subscriptionNotificationsEnabled: Boolean) {
        database.animeSubscriptionDao().upsert(
            AnimeSubscriptionEntity(
                animeId = animeId,
                notificationsEnabled = subscriptionNotificationsEnabled,
                updatedAtEpochMillis = 100L,
                lastKnownEpisodesAired = 1,
                isSubscribed = true,
                accountId = accountId,
                voiceId = "voice-a"
            )
        )
        database.catalogDao().upsert(
            CatalogAnimeEntity(
                animeId = animeId,
                title = "Test Anime",
                originalTitle = "Test Anime",
                year = 2024,
                status = "ongoing",
                genresJson = "[]",
                payloadJson = "{}",
                position = 0
            )
        )
    }

    private fun dependencies(
        subscriptionDao: com.yubera.app.core.database.dao.AnimeSubscriptionDao,
        notificationDao: com.yubera.app.core.database.dao.AnimeEpisodeNotificationDao,
        catalogDao: com.yubera.app.core.database.dao.CatalogDao
    ) = EpisodeNotificationWorkerDependencies(
        subscriptionDao = subscriptionDao,
        notificationDao = notificationDao,
        catalogDao = catalogDao,
        updatesApi = FakeUpdatesApi(),
        kodikRepository = FakeKodikRepository(),
        settingsRepository = FakeSettingsRepository(),
        tokenStore = FakeTokenStore(accountId),
        activeAccountStore = FakeActiveAccountStore(accountId)
    )

    private fun buildWorker(context: Context, runtime: EpisodeNotificationRuntime): EpisodeNotificationWorker {
        val factory = object : WorkerFactory() {
            override fun createWorker(context: Context, workerClassName: String, workerParameters: androidx.work.WorkerParameters): ListenableWorker? {
                return if (workerClassName == EpisodeNotificationWorker::class.java.name) {
                    EpisodeNotificationWorker(context, workerParameters, runtime)
                } else null
            }
        }
        return TestListenableWorkerBuilder<EpisodeNotificationWorker>(context)
            .setWorkerFactory(factory)
            .build()
    }

    private class FakeRuntime(
        private val dependencies: EpisodeNotificationWorkerDependencies,
        private val acceptsNotification: Boolean
    ) : EpisodeNotificationRuntime {
        val deliveredEpisodes = mutableListOf<Int>()

        override fun dependencies() = dependencies
        override fun notificationManager(context: Context): NotificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        override fun notificationsPermissionGranted() = true
        override fun notificationsEnabled() = true
        override fun notify(id: Int, notification: android.app.Notification) = acceptsNotification
        override fun createEpisodeNotification(context: Context, id: Int, title: String, animeId: String, episode: Int): Boolean {
            if (acceptsNotification) deliveredEpisodes += episode
            return acceptsNotification
        }
        override fun createInfoNotification(context: Context, id: Int, title: String, animeId: String) = acceptsNotification
    }

    private class FakeUpdatesApi : ShikimoriEpisodeUpdatesApi {
        override suspend fun getAnimeUpdates(request: ShikimoriGraphQlRequest) =
            ShikimoriGraphQlResponse(
                data = ShikimoriGraphQlData(
                    animes = listOf(ShikimoriAnimeUpdate(id = "42", name = "Test Anime", russian = null, episodesAired = 2))
                )
            )
    }

    private class FakeKodikRepository : KodikRepository {
        override suspend fun getSources(animeId: String) = listOf(
            KodikSource("voice-a", "Voice A", listOf(KodikEpisode(1, "1", "https://kodik.info/1"), KodikEpisode(2, "2", "https://kodik.info/2"))),
            KodikSource("voice-b", "Voice B", listOf(KodikEpisode(1, "1", "https://kodik.info/1")))
        )
    }

    private class FakeSettingsRepository : UserSettingsRepository {
        private val state = MutableStateFlow(
            UserSettings(
                notificationsEnabled = true,
                newEpisodeNotificationsEnabled = true,
                animeInfoNotificationsEnabled = false,
                pushNotificationsEnabled = false
            )
        )
        override val settings: Flow<UserSettings> = state
        override suspend fun setThemeMode(mode: ThemeMode) = Unit
        override suspend fun setNotificationsEnabled(enabled: Boolean) { state.value = state.value.copy(notificationsEnabled = enabled) }
        override suspend fun setNewEpisodeNotificationsEnabled(enabled: Boolean) { state.value = state.value.copy(newEpisodeNotificationsEnabled = enabled) }
        override suspend fun setAnimeInfoNotificationsEnabled(enabled: Boolean) { state.value = state.value.copy(animeInfoNotificationsEnabled = enabled) }
        override suspend fun setPushNotificationsEnabled(enabled: Boolean) { state.value = state.value.copy(pushNotificationsEnabled = enabled) }
        override suspend fun saveHomeRecommendations(ids: List<String>, updatedAtEpochMillis: Long) = Unit
    }

    private class FakeTokenStore(private val accountId: String) : SecureTokenStore {
        private var token: String? = "worker-test-token"
        private var account: String? = accountId
        override fun saveAccessToken(token: String) { this.token = token }
        override fun getAccessToken() = token
        override fun clearAccessToken() { token = null }
        override fun saveAuthenticatedSession(token: String, accountId: String) { this.token = token; account = accountId }
        override fun clearAuthenticatedSession() { token = null; account = null }
        override fun getAccountId() = account
        override fun savePendingAuth(auth: PendingNativeAuth) = Unit
        override fun getPendingAuth(): PendingNativeAuth? = null
        override fun clearPendingAuth() = Unit
    }

    private class FakeActiveAccountStore(accountId: String) : ActiveAccountStore {
        private val state = MutableStateFlow<String?>(accountId)
        override val activeAccountId = state
        override fun currentAccountId() = state.value
        override suspend fun activateAccount(accountId: String, accessToken: String, claimLegacyRows: Boolean) { state.value = accountId }
        override suspend fun clearActiveAccount() { state.value = null }
    }
}
