package com.yubera.app.features.player

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yubera.app.core.catalog.CatalogRepository
import com.yubera.app.core.database.entity.AnimeProgressEntity
import com.yubera.app.core.domain.library.PersonalLibraryRepository
import com.yubera.app.core.player.KodikLinkPolicy
import com.yubera.app.core.player.KodikRepository
import com.yubera.app.core.player.KodikSource
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.math.abs
import com.yubera.app.core.player.KodikPlaybackSnapshot

data class PlayerUiState(
    val animeTitle: String = "Просмотр",
    val sources: List<KodikSource> = emptyList(),
    val selectedSourceId: String? = null,
    val selectedEpisodeNumber: Int? = null,
    val selectedEpisodeUrl: String? = null,
    val progress: AnimeProgressEntity? = null,
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

@HiltViewModel
class PlayerViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val catalogRepository: CatalogRepository,
    private val kodikRepository: KodikRepository,
    private val libraryRepository: PersonalLibraryRepository
) : ViewModel() {
    private val animeId = savedStateHandle.get<String>("animeId").orEmpty()
    private val mutableState = MutableStateFlow(PlayerUiState())
    private var requestInProgress = false
    private val progressMutex = Mutex()
    private var lastSavedPositionMillis = Long.MIN_VALUE
    private var lastSavedDurationMillis = Long.MIN_VALUE
    private var lastRemoteSyncAtMillis = 0L
    val uiState = mutableState.asStateFlow()

    init { load() }

    fun selectSource(sourceId: String) {
        val source = mutableState.value.sources.firstOrNull { it.id == sourceId } ?: return
        val episode = chooseEpisodeForSource(source, mutableState.value.selectedEpisodeNumber)
        mutableState.value = mutableState.value.copy(
            selectedSourceId = source.id,
            selectedEpisodeNumber = episode?.number,
            selectedEpisodeUrl = episode?.link
        )
        episode?.let { selected ->
            viewModelScope.launch { recordOpenedEpisode(selected.number, source.id, source.title) }
        }
    }

    fun selectEpisode(number: Int) {
        val current = mutableState.value
        val source = current.sources.firstOrNull { it.id == current.selectedSourceId && it.episodes.any { episode -> episode.number == number } }
            ?: current.sources.firstOrNull { candidate -> candidate.episodes.any { it.number == number } }
            ?: return
        val episode = source.episodes.first { it.number == number }
        mutableState.value = mutableState.value.copy(
            selectedSourceId = source.id,
            selectedEpisodeNumber = episode.number,
            selectedEpisodeUrl = episode.link
        )
        viewModelScope.launch { recordOpenedEpisode(episode.number, source.id, source.title) }
    }

    fun retry() = load()

    private fun load() {
        if (requestInProgress) return
        requestInProgress = true
        viewModelScope.launch {
            mutableState.value = mutableState.value.copy(isLoading = true, errorMessage = null)
            try {
                val anime = catalogRepository.observeAnime(animeId).first()
                val sources = kodikRepository.getSources(animeId)
                val progress = libraryRepository.progress.first().firstOrNull { it.animeId == animeId }
                val preferredEpisode = progress?.episodeNumber
                val firstSource = choosePreferredKodikSource(sources, progress?.preferredSourceId, preferredEpisode)
                val firstEpisode = firstSource?.episodes?.firstOrNull { it.number == preferredEpisode }
                    ?: firstSource?.episodes?.firstOrNull()

                mutableState.value = PlayerUiState(
                    animeTitle = anime?.title ?: "Просмотр",
                    sources = sources,
                    selectedSourceId = firstSource?.id,
                    selectedEpisodeNumber = firstEpisode?.number,
                    selectedEpisodeUrl = firstEpisode?.link,
                    progress = progress,
                    isLoading = false,
                    errorMessage = if (sources.isEmpty()) "Для этого тайтла сейчас нет доступных источников Kodik." else null
                )
                firstEpisode?.let { recordOpenedEpisode(it.number, firstSource?.id, firstSource?.title) }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                mutableState.value = mutableState.value.copy(
                    isLoading = false,
                    errorMessage = "Не удалось загрузить плеер. Проверьте подключение и повторите попытку."
                )
            } finally {
                requestInProgress = false
            }
        }
    }

    private suspend fun recordOpenedEpisode(number: Int, sourceId: String?, sourceName: String?) = progressMutex.withLock {
        val current = mutableState.value
        val selected = current.sources
            .firstOrNull { it.id == current.selectedSourceId }
            ?.episodes
            ?.firstOrNull { it.number == number }
            ?: return@withLock
        if (current.selectedEpisodeNumber != number || current.selectedSourceId != sourceId ||
            !KodikLinkPolicy.isTrustedHttpsUrl(selected.link)
        ) return@withLock

        val existing = libraryRepository.progress.first().firstOrNull { it.animeId == animeId }
        val now = System.currentTimeMillis()
        if (existing?.episodeNumber == number && existing.preferredSourceId == sourceId) {
            lastSavedPositionMillis = existing.positionMillis
            lastSavedDurationMillis = existing.durationMillis
            lastRemoteSyncAtMillis = now
            mutableState.value = mutableState.value.copy(progress = existing)
            return@withLock
        }

        val sameEpisode = existing?.episodeNumber == number
        val openedProgress = AnimeProgressEntity(
            animeId = animeId,
            seasonNumber = retainKnownPlayerSeasonNumber(existing),
            episodeNumber = number,
            positionMillis = if (sameEpisode) existing?.positionMillis ?: 0L else 0L,
            durationMillis = if (sameEpisode) existing?.durationMillis ?: 0L else 0L,
            updatedAtEpochMillis = now,
            preferredSourceId = sourceId,
            preferredSourceName = sourceName,
            completedEpisodeNumber = existing?.completedEpisodeNumber,
            completedAtEpochMillis = existing?.completedAtEpochMillis
        )
        libraryRepository.saveProgress(openedProgress)
        lastSavedPositionMillis = openedProgress.positionMillis
        lastSavedDurationMillis = openedProgress.durationMillis
        lastRemoteSyncAtMillis = now
        mutableState.value = mutableState.value.copy(progress = openedProgress)
    }

    internal fun recordPlaybackSnapshot(snapshot: KodikPlaybackSnapshot) {
        val current = mutableState.value
        val sourceId = current.selectedSourceId ?: return
        val episodeNumber = current.selectedEpisodeNumber ?: return
        val selected = current.sources.firstOrNull { it.id == sourceId }
            ?.episodes?.firstOrNull { it.number == episodeNumber } ?: return
        if (!KodikLinkPolicy.isTrustedHttpsUrl(selected.link)) return
        if (!snapshot.started && !snapshot.ended) return
        viewModelScope.launch {
            progressMutex.withLock {
                val previous = libraryRepository.progress.first().firstOrNull { it.animeId == animeId }
                if (previous != null && (previous.episodeNumber != episodeNumber || previous.preferredSourceId != sourceId)) return@withLock
                val now = System.currentTimeMillis()
                val duration = maxOf(snapshot.durationMillis, previous?.durationMillis ?: 0L)
                val position = if (snapshot.ended && duration > 0L) duration else snapshot.positionMillis
                val completed = if (snapshot.ended) maxOf(previous?.completedEpisodeNumber ?: 0, episodeNumber) else previous?.completedEpisodeNumber
                val completedAt = if (snapshot.ended && episodeNumber > (previous?.completedEpisodeNumber ?: 0)) now else previous?.completedAtEpochMillis
                val progress = AnimeProgressEntity(
                    animeId = animeId,
                    seasonNumber = previous?.seasonNumber,
                    episodeNumber = episodeNumber,
                    positionMillis = position,
                    durationMillis = duration,
                    updatedAtEpochMillis = now,
                    preferredSourceId = sourceId,
                    preferredSourceName = current.sources.firstOrNull { it.id == sourceId }?.title,
                    completedEpisodeNumber = completed,
                    completedAtEpochMillis = completedAt
                )
                val changedByEnough = lastSavedPositionMillis == Long.MIN_VALUE ||
                    abs(position - lastSavedPositionMillis) >= PROGRESS_SAVE_INTERVAL_MILLIS
                val durationChanged = duration != lastSavedDurationMillis
                if (!snapshot.ended && !snapshot.forceSave && !changedByEnough && !durationChanged) return@withLock
                val syncRemote = snapshot.ended || now - lastRemoteSyncAtMillis >= REMOTE_SYNC_INTERVAL_MILLIS
                libraryRepository.savePlaybackProgress(progress, syncRemote)
                lastSavedPositionMillis = position
                lastSavedDurationMillis = duration
                if (syncRemote) lastRemoteSyncAtMillis = now
                mutableState.value = mutableState.value.copy(progress = progress)
            }
        }
    }

    private companion object {
        const val PROGRESS_SAVE_INTERVAL_MILLIS = 5_000L
        const val REMOTE_SYNC_INTERVAL_MILLIS = 60_000L
    }
}

internal fun choosePreferredKodikSource(sources: List<KodikSource>, preferredSourceId: String?, preferredEpisode: Int?): KodikSource? {
    if (sources.isEmpty()) return null
    if (preferredSourceId != null) {
        sources.firstOrNull { it.id == preferredSourceId && (preferredEpisode == null || it.episodes.any { episode -> episode.number == preferredEpisode }) }?.let { return it }
    }
    if (preferredEpisode != null) sources.firstOrNull { source -> source.episodes.any { it.number == preferredEpisode } }?.let { return it }
    return sources.firstOrNull()
}

internal fun chooseEpisodeForSource(source: KodikSource, preferredEpisode: Int?): com.yubera.app.core.player.KodikEpisode? =
    source.episodes.firstOrNull { it.number == preferredEpisode } ?: source.episodes.firstOrNull()
