package com.yubera.app.features.notifications

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yubera.app.core.catalog.CatalogRepository
import com.yubera.app.core.database.dao.AnimeEpisodeNotificationDao
import com.yubera.app.core.database.dao.DeliveredEpisodeNotificationRow
import com.yubera.app.core.session.ActiveAccountStore
import com.yubera.app.core.catalog.AnimeCatalogItem
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class NotificationsViewModel @Inject constructor(
    private val notificationDao: AnimeEpisodeNotificationDao,
    private val activeAccountStore: ActiveAccountStore,
    catalogRepository: CatalogRepository
) : ViewModel() {
    val catalog = catalogRepository.observeCatalog().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyList()
    )

    val notifications = activeAccountStore.activeAccountId.flatMapLatest { accountId ->
        if (accountId.isNullOrBlank()) flowOf(emptyList())
        else notificationDao.observeDeliveredNotifications(accountId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun markAllRead() {
        val accountId = activeAccountStore.currentAccountId() ?: return
        viewModelScope.launch {
            notificationDao.markAllDeliveredAsRead(accountId, System.currentTimeMillis())
        }
    }

    fun markRead(notification: DeliveredEpisodeNotificationRow) {
        val accountId = activeAccountStore.currentAccountId() ?: return
        if (notification.accountId != accountId || notification.readAtEpochMillis != null) return
        viewModelScope.launch {
            notificationDao.markNotificationRead(
                accountId = accountId,
                animeId = notification.animeId,
                episodeNumber = notification.episodeNumber,
                readAt = System.currentTimeMillis()
            )
        }
    }

    fun deleteRead() {
        val accountId = activeAccountStore.currentAccountId() ?: return
        viewModelScope.launch { notificationDao.deleteReadNotifications(accountId) }
    }

    fun delete(notification: DeliveredEpisodeNotificationRow) {
        val accountId = activeAccountStore.currentAccountId() ?: return
        if (notification.accountId != accountId) return
        viewModelScope.launch {
            notificationDao.deleteNotification(
                accountId = accountId,
                animeId = notification.animeId,
                episodeNumber = notification.episodeNumber
            )
        }
    }
}
