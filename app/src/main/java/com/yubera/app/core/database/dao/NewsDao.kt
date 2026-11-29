package com.yubera.app.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.yubera.app.core.database.entity.NewsArticleEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface NewsDao {
 @Query("SELECT * FROM news_articles WHERE isInFeed = 1 ORDER BY createdAt DESC") fun observeFeed(): Flow<List<NewsArticleEntity>>
 @Query("SELECT news_articles.* FROM news_articles INNER JOIN news_bookmarks ON news_articles.id = news_bookmarks.articleId ORDER BY news_bookmarks.savedAtEpochMillis DESC") fun observeBookmarked(): Flow<List<NewsArticleEntity>>
 @Query("SELECT * FROM news_articles ORDER BY createdAt DESC") fun observeAll(): Flow<List<NewsArticleEntity>>
 @Query("SELECT * FROM news_articles WHERE id = :id LIMIT 1") suspend fun getById(id: Long): NewsArticleEntity?
 @Query("SELECT MAX(feedFetchedAtEpochMillis) FROM news_articles WHERE isInFeed = 1") suspend fun getLastFetchTime(): Long?
 @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertAll(items: List<NewsArticleEntity>)
 @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun upsert(item: NewsArticleEntity)
 @Query("UPDATE news_articles SET isInFeed = 0 WHERE id NOT IN (:currentFeedIds)") suspend fun markOutsideFeed(currentFeedIds: List<Long>)
 @Query("DELETE FROM news_articles WHERE id NOT IN (:currentFeedIds) AND id NOT IN (SELECT articleId FROM news_bookmarks)") suspend fun deleteUnbookmarkedOutsideFeed(currentFeedIds: List<Long>)
 @Query("DELETE FROM news_articles WHERE id = :articleId AND isInFeed = 0 AND id NOT IN (SELECT articleId FROM news_bookmarks)") suspend fun deleteIfNotInFeedOrBookmarked(articleId: Long)
 @Transaction suspend fun replaceFeed(items: List<NewsArticleEntity>) {
  if (items.isNotEmpty()) {
   val currentIds = items.map(NewsArticleEntity::id)
   insertAll(items)
   markOutsideFeed(currentIds)
   deleteUnbookmarkedOutsideFeed(currentIds)
  }
 }
}