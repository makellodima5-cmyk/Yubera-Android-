package com.yubera.app.features.news

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yubera.app.core.database.entity.NewsArticleEntity
import com.yubera.app.core.news.NewsCategory
import com.yubera.app.core.news.NewsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class NewsUiState(val articles: List<NewsArticleEntity> = emptyList(), val bookmarkedIds: Set<Long> = emptySet(), val query: String = "", val selectedCategory: NewsCategory = NewsCategory.ALL, val showBookmarkedOnly: Boolean = false, val isRefreshing: Boolean = false, val errorMessage: String? = null)
private data class FeedState(val articles: List<NewsArticleEntity>, val query: String, val category: NewsCategory, val savedOnly: Boolean)
@HiltViewModel
class NewsViewModel @Inject constructor(private val repository: NewsRepository) : ViewModel() {
 private val query = MutableStateFlow(""); private val category = MutableStateFlow(NewsCategory.ALL); private val savedOnly = MutableStateFlow(false); private val refreshing = MutableStateFlow(false); private val error = MutableStateFlow<String?>(null); private val bookmarkingIds = MutableStateFlow<Set<Long>>(emptySet()); private var loaded = false
 private val feed = combine(repository.observeNews(), repository.observeBookmarkedNews(), query, category, savedOnly) { all, saved, q, c, only -> FeedState(filterNews(all, saved, q, c, only), q, c, only) }
 val uiState = combine(feed, repository.observeBookmarkedIds(), refreshing, error, bookmarkingIds) { f, ids, busy, message, pending -> NewsUiState(f.articles, ids.toSet() + pending, f.query, f.category, f.savedOnly, busy, message) }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), NewsUiState())
 fun ensureLoaded() { if (!loaded) { loaded = true; refreshInternal(force = false) } }
 fun onQueryChange(value: String) { query.value = value }
 fun selectCategory(value: NewsCategory) { category.value = value }
 fun showBookmarkedOnly(value: Boolean) { savedOnly.value = value }
 fun toggleBookmark(id: Long) {
  if (id in bookmarkingIds.value) return
  val shouldSave = id !in repositoryBookmarkSnapshot
  // The actual bookmarked state is emitted by Room; pending IDs prevent repeated taps during full-body fetch.
  viewModelScope.launch {
   error.value = null
   bookmarkingIds.value = bookmarkingIds.value + id
   try {
    repository.setBookmarked(id, shouldSave)
   } catch (cancelled: CancellationException) {
    throw cancelled
   } catch (_: Exception) {
    error.value = if (shouldSave) "Не удалось загрузить полный текст. Публикация не добавлена в офлайн-закладки." else "Не удалось удалить закладку."
   } finally {
    bookmarkingIds.value = bookmarkingIds.value - id
   }
  }
 }
 private val repositoryBookmarkSnapshot: Set<Long> get() = uiState.value.bookmarkedIds - bookmarkingIds.value
 fun refresh() = refreshInternal(force = true)
 private fun refreshInternal(force: Boolean) { if (refreshing.value) return; viewModelScope.launch { refreshing.value = true; error.value = null; try { repository.refresh(force) } catch (cancelled: CancellationException) { throw cancelled } catch (_: Exception) { error.value = "Не удалось обновить ленту. Сохранённые публикации остались доступны." } finally { refreshing.value = false } } }
}