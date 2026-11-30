package com.yubera.app.features.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.yubera.app.MainActivity
import com.yubera.app.core.database.dao.AnimeEpisodeNotificationDao
import com.yubera.app.core.database.dao.AnimeSubscriptionDao
import com.yubera.app.core.database.dao.CatalogDao
import com.yubera.app.core.database.entity.AnimeEpisodeNotificationEntity
import com.yubera.app.core.session.ActiveAccountStore
import com.yubera.app.core.player.KodikRepository
import com.yubera.app.core.session.SecureTokenStore
import com.yubera.app.data.news.ShikimoriEpisodeUpdatesApi
import com.yubera.app.data.news.ShikimoriGraphQlRequest
import com.yubera.app.data.settings.UserSettingsRepository
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first

@EntryPoint
@InstallIn(SingletonComponent::class)
interface EpisodeNotificationWorkerEntryPoint {
    fun animeSubscriptionDao(): AnimeSubscriptionDao
    fun animeEpisodeNotificationDao(): AnimeEpisodeNotificationDao
    fun catalogDao(): CatalogDao
    fun shikimoriEpisodeUpdatesApi(): ShikimoriEpisodeUpdatesApi
    fun kodikRepository(): KodikRepository
    fun userSettingsRepository(): UserSettingsRepository
    fun secureTokenStore(): SecureTokenStore
    fun activeAccountStore(): ActiveAccountStore
}

internal class GlobalNotificationsDisabledException : Exception()
internal class ActiveAccountChangedException : Exception()

internal data class EpisodeNotificationWorkerDependencies(
    val subscriptionDao: AnimeSubscriptionDao,
    val notificationDao: AnimeEpisodeNotificationDao,
    val catalogDao: CatalogDao,
    val updatesApi: ShikimoriEpisodeUpdatesApi,
    val kodikRepository: KodikRepository,
    val settingsRepository: UserSettingsRepository,
    val tokenStore: SecureTokenStore,
    val activeAccountStore: ActiveAccountStore
)

internal interface EpisodeNotificationRuntime {
    fun dependencies(): EpisodeNotificationWorkerDependencies
    fun notificationManager(context: Context): NotificationManager
    fun notificationsPermissionGranted(): Boolean
    fun notificationsEnabled(): Boolean
    fun notify(id: Int, notification: android.app.Notification): Boolean
    fun createEpisodeNotification(context: Context, id: Int, title: String, animeId: String, episode: Int): Boolean
    fun createInfoNotification(context: Context, id: Int, title: String, animeId: String): Boolean
}

internal class AndroidEpisodeNotificationRuntime(
    private val context: Context
) : EpisodeNotificationRuntime {
    override fun dependencies(): EpisodeNotificationWorkerDependencies {
        val entry = EntryPointAccessors.fromApplication(context, EpisodeNotificationWorkerEntryPoint::class.java)
        return EpisodeNotificationWorkerDependencies(
            subscriptionDao = entry.animeSubscriptionDao(),
            notificationDao = entry.animeEpisodeNotificationDao(),
            catalogDao = entry.catalogDao(),
            updatesApi = entry.shikimoriEpisodeUpdatesApi(),
            kodikRepository = entry.kodikRepository(),
            settingsRepository = entry.userSettingsRepository(),
            tokenStore = entry.secureTokenStore(),
            activeAccountStore = entry.activeAccountStore()
        )
    }

    override fun notificationManager(context: Context): NotificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    override fun notificationsPermissionGranted(): Boolean = Build.VERSION.SDK_INT < 33 ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

    override fun notificationsEnabled(): Boolean = NotificationManagerCompat.from(context).areNotificationsEnabled()

    override fun notify(id: Int, notification: android.app.Notification): Boolean = try {
        NotificationManagerCompat.from(context).notify(id, notification)
        true
    } catch (_: SecurityException) {
        false
    }

    override fun createEpisodeNotification(context: Context, id: Int, title: String, animeId: String, episode: Int): Boolean {
        val intent = android.content.Intent(context, MainActivity::class.java).apply {
            action = MainActivity.ACTION_OPEN_EPISODE
            putExtra(MainActivity.EXTRA_ANIME_ID, animeId)
            putExtra(MainActivity.EXTRA_EPISODE_NUMBER, episode)
            flags = android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP or android.content.Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pending = PendingIntent.getActivity(context, id, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val notification = NotificationCompat.Builder(context, EpisodeNotificationWorker.CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText("Вышла новая серия: $episode")
            .setContentIntent(pending)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
        return notify(id, notification)
    }

    override fun createInfoNotification(context: Context, id: Int, title: String, animeId: String): Boolean {
        val intent = android.content.Intent(context, MainActivity::class.java).apply {
            action = MainActivity.ACTION_OPEN_EPISODE
            putExtra(MainActivity.EXTRA_ANIME_ID, animeId)
            flags = android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP or android.content.Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pending = PendingIntent.getActivity(context, id, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val notification = NotificationCompat.Builder(context, EpisodeNotificationWorker.CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText("Обновилась информация об отслеживаемом тайтле")
            .setContentIntent(pending)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
        return notify(id, notification)
    }
}

class EpisodeNotificationWorker @JvmOverloads internal constructor(
    context: Context,
    params: WorkerParameters,
    private val runtime: EpisodeNotificationRuntime = AndroidEpisodeNotificationRuntime(context)
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val dependencies = runtime.dependencies()
        val tokenStore = dependencies.tokenStore
        val activeAccountStore = dependencies.activeAccountStore
        val token = tokenStore.getAccessToken() ?: return Result.success()
        val accountId = tokenStore.getAccountId()
            ?.takeIf { it.isNotBlank() && it != ActiveAccountStore.LEGACY_UNASSIGNED_ACCOUNT_ID }
            ?: return Result.success()
        if (!sessionMatches(tokenStore, activeAccountStore, token, accountId)) return Result.success()

        return try {
            val settingsRepository = dependencies.settingsRepository
            val settings = settingsRepository.settings.first()
            val infoNotificationsEnabled = settings.notificationsEnabled && settings.animeInfoNotificationsEnabled
            val episodeNotificationsEnabled = settings.notificationsEnabled && settings.newEpisodeNotificationsEnabled
            val manager = runtime.notificationManager(applicationContext)
            createChannel(manager)
            if ((!infoNotificationsEnabled && !episodeNotificationsEnabled) ||
                !runtime.notificationsPermissionGranted() || !notificationsAvailable(manager)
            ) return Result.success()

            val subscriptionDao = dependencies.subscriptionDao
            val subscriptions = subscriptionDao.getAll(accountId).filter { it.isSubscribed }
            if (subscriptions.isEmpty()) return Result.success()

            val catalogDao = dependencies.catalogDao
            val titles = catalogDao.getAll().associate { it.animeId to it.title }.toMutableMap()
            val notificationDao = dependencies.notificationDao
            val api = dependencies.updatesApi
            val kodikRepository = dependencies.kodikRepository
            val batches = subscriptions.chunked(MAX_IDS_PER_QUERY)

            batches.forEachIndexed { batchIndex, batch ->
                ensureCurrentAccount(tokenStore, activeAccountStore, token, accountId)
                val ids = batch.mapNotNull { it.animeId.toLongOrNull()?.takeIf { value -> value > 0 } }
                if (ids.isNotEmpty()) {
                    val idList = ids.joinToString(",")
                    val query = "{ animes(ids: \"" + idList + "\", limit: " + ids.size + ") { id name russian episodesAired } }"
                    val response = api.getAnimeUpdates(ShikimoriGraphQlRequest(query))
                    if (response.errors.isNotEmpty()) throw IllegalStateException(response.errors.joinToString { it.message })
                    ensureCurrentAccount(tokenStore, activeAccountStore, token, accountId)
                    val updates = response.data?.animes.orEmpty().associateBy { it.id }

                    batch.forEach { subscription ->
                        ensureCurrentAccount(tokenStore, activeAccountStore, token, accountId)
                        val update = updates[subscription.animeId]
                        if (infoNotificationsEnabled && subscription.notificationsEnabled && update != null) {
                            val currentTitle = titles[subscription.animeId]
                            val latestTitle = update.displayName
                            if (!currentTitle.isNullOrBlank() && latestTitle.isNotBlank() && currentTitle != latestTitle) {
                                if (showInfoNotification(stableInfoId(accountId, subscription.animeId), latestTitle, subscription.animeId)) {
                                    catalogDao.getById(subscription.animeId)?.let { current ->
                                        catalogDao.upsert(current.copy(title = latestTitle))
                                    }
                                    titles[subscription.animeId] = latestTitle
                                }
                            }
                        }

                        // Episode notifications are source-specific: never fall back to title-level Shikimori counts.
                        val selectedVoiceId = subscription.voiceId?.takeIf(String::isNotBlank) ?: return@forEach
                        val sources = kodikRepository.getSources(subscription.animeId)
                        val count = EpisodeNotificationPolicy.selectedVoiceEpisodeCount(selectedVoiceId, sources)
                            ?: return@forEach
                        val previous = subscription.lastKnownEpisodesAired
                        EpisodeNotificationPolicy.selectedVoiceReleasedEpisodes(selectedVoiceId, sources, previous).forEach { episode ->
                            ensureCurrentAccount(tokenStore, activeAccountStore, token, accountId)
                            notificationDao.insertIfNew(AnimeEpisodeNotificationEntity(
                                animeId = subscription.animeId,
                                episodeNumber = episode,
                                createdAtEpochMillis = System.currentTimeMillis(),
                                accountId = accountId
                            ))
                            val saved = notificationDao.getByEpisode(accountId, subscription.animeId, episode)
                            if (saved?.deliveredAtEpochMillis == null) {
                                val currentSubscription = subscriptionDao.getByAnimeId(accountId, subscription.animeId)
                                val currentSettings = settingsRepository.settings.first()
                                val userDeliveryEnabled = currentSubscription?.isSubscribed == true &&
                                    EpisodeNotificationPolicy.shouldDeliverNotification(
                                        notificationsEnabled = currentSettings.notificationsEnabled,
                                        newEpisodeNotificationsEnabled = currentSettings.newEpisodeNotificationsEnabled,
                                        subscriptionNotificationsEnabled = currentSubscription.notificationsEnabled,
                                        systemNotificationsEnabled = true
                                    )
                                if (userDeliveryEnabled && episodeNotificationsEnabled) {
                                    val title = titles[subscription.animeId]
                                        ?: update?.displayName?.ifBlank { "Аниме " + subscription.animeId }
                                            ?: "Аниме " + subscription.animeId
                                    val notificationId = stableId(accountId, subscription.animeId, episode)
                                    val delivery = deliverEpisodeNotification(
                                        sessionIsCurrent = {
                                            sessionMatches(tokenStore, activeAccountStore, token, accountId)
                                        },
                                        notificationsAllowed = {
                                            runtime.notificationsPermissionGranted() && notificationsAvailable(manager)
                                        },
                                        sendNotification = {
                                            showNotification(notificationId, title, subscription.animeId, episode)
                                        },
                                        markDelivered = {
                                            notificationDao.markDelivered(
                                                accountId,
                                                subscription.animeId,
                                                episode,
                                                System.currentTimeMillis()
                                            )
                                        }
                                    )
                                    when (delivery) {
                                        EpisodeNotificationDeliveryResult.DELIVERED -> Unit
                                        EpisodeNotificationDeliveryResult.SESSION_CHANGED ->
                                            throw ActiveAccountChangedException()
                                        EpisodeNotificationDeliveryResult.SYSTEM_UNAVAILABLE ->
                                            throw GlobalNotificationsDisabledException()
                                        EpisodeNotificationDeliveryResult.RETRY ->
                                            throw IllegalStateException("Notification delivery failed; retry without advancing watermark")
                                    }
                                }
                            }
                        }

                        ensureCurrentAccount(tokenStore, activeAccountStore, token, accountId)
                        val watermark = EpisodeNotificationPolicy.nextWatermark(previous, count) ?: return@forEach
                        subscriptionDao.updateEpisodeWatermark(accountId, subscription.animeId, watermark)
                    }
                }
                if (batchIndex < batches.lastIndex) delay(REQUEST_SPACING_MILLIS)
            }
            Result.success()
        } catch (_: GlobalNotificationsDisabledException) {
            Result.success()
        } catch (_: ActiveAccountChangedException) {
            Result.success()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            Result.retry()
        }
    }

    private fun sessionMatches(
        tokenStore: SecureTokenStore,
        activeAccountStore: ActiveAccountStore,
        token: String,
        accountId: String
    ): Boolean =
        tokenStore.getAccessToken() == token &&
            tokenStore.getAccountId() == accountId &&
            activeAccountStore.currentAccountId() == accountId

    private fun ensureCurrentAccount(
        tokenStore: SecureTokenStore,
        activeAccountStore: ActiveAccountStore,
        token: String,
        accountId: String
    ) {
        if (!sessionMatches(tokenStore, activeAccountStore, token, accountId)) {
            throw ActiveAccountChangedException()
        }
    }

    private fun hasPermission(): Boolean = runtime.notificationsPermissionGranted()

    private fun createChannel(manager: NotificationManager) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            manager.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, "Новые серии", NotificationManager.IMPORTANCE_DEFAULT).apply {
                    description = "Новые эпизоды аниме из ваших подписок"
                }
            )
        }
    }

    private fun notificationsAvailable(manager: NotificationManager): Boolean {
        if (!runtime.notificationsEnabled()) return false
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.O ||
            manager.getNotificationChannel(CHANNEL_ID)?.importance != NotificationManager.IMPORTANCE_NONE
    }

    private fun showNotification(id: Int, title: String, animeId: String, episode: Int): Boolean =
        runtime.notificationsPermissionGranted() && runtime.createEpisodeNotification(applicationContext, id, title, animeId, episode)

    private fun showInfoNotification(id: Int, title: String, animeId: String): Boolean =
        runtime.notificationsPermissionGranted() && runtime.createInfoNotification(applicationContext, id, title, animeId)

    private fun stableInfoId(accountId: String, animeId: String): Int =
        (31 * accountId.hashCode() + animeId.hashCode()) xor INFO_NOTIFICATION_SALT

    private fun stableId(accountId: String, animeId: String, episode: Int): Int = 31 * (31 * accountId.hashCode() + animeId.hashCode()) + episode

    companion object {
        const val CHANNEL_ID = "yubera_new_episodes"
        const val MAX_IDS_PER_QUERY = 50
        const val REQUEST_SPACING_MILLIS = 700L
        const val INFO_NOTIFICATION_SALT = 0x51A7
    }
}
