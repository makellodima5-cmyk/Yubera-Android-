package com.yubera.app.data.news

import com.yubera.app.core.database.dao.NewsBookmarkDao
import com.yubera.app.core.database.dao.NewsDao
import com.yubera.app.core.database.entity.NewsArticleEntity
import com.yubera.app.core.database.entity.NewsBookmarkEntity
import com.yubera.app.core.news.NewsCategory
import com.yubera.app.core.news.NewsRepository
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class RemoteNewsRepository @Inject constructor(private val api: ShikimoriNewsApi, private val newsDao: NewsDao, private val bookmarkDao: NewsBookmarkDao) : NewsRepository {
 private val feedRefreshMutex = Mutex()
 private val articleRefreshMutex = Mutex()
 override fun observeNews(): Flow<List<NewsArticleEntity>> = newsDao.observeFeed()
 override fun observeBookmarkedNews(): Flow<List<NewsArticleEntity>> = newsDao.observeBookmarked()
 override fun observeBookmarkedIds(): Flow<List<Long>> = bookmarkDao.observeBookmarkedIds()
 override fun observeNewsArticle(articleId: Long): Flow<NewsArticleEntity?> = newsDao.observeAll().map { it.firstOrNull { row -> row.id == articleId } }
 override suspend fun setBookmarked(articleId: Long, bookmarked: Boolean) = withContext(Dispatchers.IO) {
  if (bookmarked) {
   // Persist the bookmark using the local feed/cache row immediately; full article is best-effort.
   val cached = newsDao.getById(articleId) ?: run {
    try {
     refreshArticle(articleId)
    } catch (cancelled: CancellationException) {
     throw cancelled
    } catch (_: Exception) {
     // A network failure must not prevent saving a bookmark when local article metadata exists.
    }
    newsDao.getById(articleId)
   }
   requireNotNull(cached) { "Публикация недоступна для сохранения." }
   bookmarkDao.save(NewsBookmarkEntity(articleId, System.currentTimeMillis()))
   if (cached.bodyText.isNullOrBlank()) {
    try {
     refreshArticle(articleId)
    } catch (cancelled: CancellationException) {
     throw cancelled
    } catch (_: Exception) {
     // Keep the saved teaser so the bookmarked publication can still be opened offline.
    }
   }
  } else {
   bookmarkDao.remove(articleId)
   newsDao.deleteIfNotInFeedOrBookmarked(articleId)
  }
 }
 override suspend fun refresh(force: Boolean) = withContext(Dispatchers.IO) {
  feedRefreshMutex.withLock {
   val last = newsDao.getLastFetchTime() ?: 0L
   val now = System.currentTimeMillis()
   if (!force && now - last < FEED_TTL) return@withLock
   val found = linkedMapOf<Long, ShikimoriTopicDto>()
   for (page in 1..MAX_PAGES) {
    val items = api.getNews(page = page, limit = PAGE_SIZE)
    items.filter { it.id > 0 && it.topicTitle.isNotBlank() }.forEach { found[it.id] = it }
    if (items.size < PAGE_SIZE) break
   }
   if (found.isEmpty()) return@withLock
   val rows = found.values.map { topic ->
    val rawBody = topic.body.orEmpty(); val mediaHtml = listOfNotNull(topic.body, topic.htmlBody, topic.htmlFooter).joinToString("\n"); val text = cleanText(rawBody); val previous = newsDao.getById(topic.id)
    NewsArticleEntity(topic.id, topic.topicTitle.trim(), text.take(MAX_SUMMARY), topic.createdAt, topic.commentsCount?.coerceAtLeast(0) ?: 0, topic.user?.nickname.orEmpty(), topic.linked?.russian?.takeIf(String::isNotBlank) ?: topic.linked?.name, NewsCategory.classify(topic.topicTitle, text).name, sourceUrl(topic.id), imageFrom(mediaHtml) ?: topic.linked?.image?.preview ?: topic.linked?.image?.original ?: topic.linked?.image?.x96 ?: topic.linked?.image?.x48 ?: previous?.imageUrl, extractNewsVideoUrl(mediaHtml) ?: if (mediaHtml.isBlank()) previous?.videoUrl else null, previous?.bodyText, topic.linkedId ?: topic.linked?.id ?: previous?.linkedAnimeId, previous?.lastFetchedAtEpochMillis, now, isInFeed = true, videoUrlsJson = encodeNewsVideoUrls(mediaHtml) ?: if (mediaHtml.isBlank()) previous?.videoUrlsJson else null)
   }
   newsDao.replaceFeed(rows)
  }
 }
 override suspend fun refreshArticle(articleId: Long) = withContext(Dispatchers.IO) {
  articleRefreshMutex.withLock {
   val cached = newsDao.getById(articleId); val now = System.currentTimeMillis()
   if (cached?.bodyText?.isNotBlank() == true && cached.lastFetchedAtEpochMillis?.let { now - it < ARTICLE_TTL } == true) return@withLock
   val remote = api.getTopic(articleId); val text = cleanText(remote.body.orEmpty()).take(MAX_BODY); val raw = remote.body.orEmpty(); val mediaHtml = listOfNotNull(remote.body, remote.htmlBody, remote.htmlFooter).joinToString("\n")
   newsDao.upsert(NewsArticleEntity(remote.id, remote.topicTitle.ifBlank { cached?.title.orEmpty() }, text.take(MAX_SUMMARY).ifBlank { cached?.summary.orEmpty() }, remote.createdAt.ifBlank { cached?.createdAt.orEmpty() }, remote.commentsCount?.coerceAtLeast(0) ?: cached?.commentsCount ?: 0, remote.user?.nickname?.takeIf(String::isNotBlank) ?: cached?.authorName.orEmpty(), remote.linked?.russian?.takeIf(String::isNotBlank) ?: remote.linked?.name ?: cached?.linkedTitle, NewsCategory.classify(remote.topicTitle, text).name, sourceUrl(remote.id), imageFrom(mediaHtml) ?: remote.linked?.image?.preview ?: remote.linked?.image?.original ?: remote.linked?.image?.x96 ?: remote.linked?.image?.x48 ?: cached?.imageUrl, extractNewsVideoUrl(mediaHtml) ?: if (mediaHtml.isBlank()) cached?.videoUrl else null, text.ifBlank { cached?.bodyText }, remote.linkedId ?: remote.linked?.id ?: cached?.linkedAnimeId, now, cached?.feedFetchedAtEpochMillis, cached?.isInFeed ?: false, encodeNewsVideoUrls(mediaHtml) ?: if (mediaHtml.isBlank()) cached?.videoUrlsJson else null))
  }
 }
 private fun sourceUrl(id: Long) = "https://shikimori.one/forum/news/" + id
 private fun cleanText(raw: String): String = cleanNewsHtmlText(raw)
 private fun imageFrom(raw: String): String? = Regex("""(?is)<img[^>]+src=["'](https://[^"']+)["']""").find(raw)?.groupValues?.getOrNull(1)?.takeIf { it.length <= 2048 && !it.contains("avatar", true) }

 companion object { const val PAGE_SIZE = 30; const val MAX_PAGES = 3; const val MAX_SUMMARY = 600; const val MAX_BODY = 40000; const val FEED_TTL = 30 * 60 * 1000L; const val ARTICLE_TTL = 24 * 60 * 60 * 1000L }
}

internal fun extractNewsVideoUrls(raw: String): List<String> {
    val regex = Regex("""(?i)(https?://(?:www\.)?(?:youtube\.com/(?:watch\?v=[^\s&<>]+|embed/[^\s?<>]+|shorts/[^\s?<>]+)|youtu\.be/[^\s?<>]+))""")
    return regex.findAll(raw)
        .map { it.groupValues[1].replace("http://", "https://").trimEnd('.', ',', ')', ']', '"', '\'') }
        .mapNotNull { url -> newsYoutubeVideoId(url)?.let { id -> "https://www.youtube.com/watch?v=$id" } }
        .distinct()
        .toList()
}

internal fun extractNewsVideoUrl(raw: String): String? = extractNewsVideoUrls(raw).firstOrNull()

private fun encodeNewsVideoUrls(raw: String): String? =
    extractNewsVideoUrls(raw).takeIf { it.isNotEmpty() }?.let { Json.encodeToString(it) }

internal fun newsYoutubeVideoId(value: String): String? {
    val uri = runCatching { java.net.URI(value.trim()) }.getOrNull() ?: return null
    if (!uri.scheme.equals("https", true) && !uri.scheme.equals("http", true)) return null
    if (uri.rawUserInfo != null || (uri.port != -1 && uri.port != 80 && uri.port != 443)) return null
    val host = uri.host?.lowercase() ?: return null
    val id = when (host) {
        "youtu.be" -> uri.path?.trim('/')?.split('/')?.firstOrNull()
        "youtube.com", "www.youtube.com", "m.youtube.com", "youtube-nocookie.com", "www.youtube-nocookie.com" -> {
            val segments = uri.path?.trim('/')?.split('/').orEmpty()
            when (segments.firstOrNull()) {
                "watch" -> uri.rawQuery?.split('&')?.firstOrNull { it.startsWith("v=") }?.substringAfter("v=")
                "embed", "shorts" -> segments.getOrNull(1)
                else -> null
            }
        }
        else -> null
    }
    return id?.takeIf { it.matches(Regex("[A-Za-z0-9_-]{6,20}")) }
}

/**
 * Converts Shikimori HTML snippets into compact plain text without Android APIs.
 * Keeping this parser platform-independent makes repository logic testable on the JVM.
 */
internal fun cleanNewsHtmlText(raw: String): String {
    val withoutActiveContent = raw
        .replace(Regex("(?is)<script\\b[^>]*>.*?</script\\s*>"), " ")
        .replace(Regex("(?is)<style\\b[^>]*>.*?</style\\s*>"), " ")

    // Preserve safe HTTPS anchor destinations as text before stripping markup.
    // Scripts, styles, non-HTTPS schemes and malformed URLs never become links.
    val withLinks = withoutActiveContent.replace(
        Regex("""(?is)<a\b[^>]*href\s*=\s*["'](https://[^"'<>]+)["'][^>]*>(.*?)</a\s*>""")
    ) { match ->
        val url = decodeNewsHtmlEntities(match.groupValues[1]).trim()
        if (isSafeNewsLink(url)) "${match.groupValues[2]} ($url)" else match.groupValues[2]
    }

    // Preserve word boundaries between block elements before removing the markup.
    val withBoundaries = withLinks
        .replace(Regex("(?i)<br\\s*/?>"), " ")
        .replace(Regex("(?i)</(?:p|div|li|h[1-6]|blockquote|tr)\\s*>"), " ")
        .replace(Regex("(?i)<li\\b[^>]*>"), "• ")

    // Decode entities only after stripping tags, so escaped '<' and '>' remain text.
    val withoutTags = withBoundaries.replace(Regex("<[^>]*>"), " ")
    return decodeNewsHtmlEntities(withoutTags)
        .replace('\u00a0', ' ')
        .replace(Regex("\\s+"), " ")
        .trim()
}

private val NEWS_LINK_REGEX = Regex("""https://[^\s<>()\[\]{}"']+""")

/** Returns distinct, syntactically valid HTTPS links preserved from publication text. */
internal fun extractNewsLinks(text: String): List<String> = NEWS_LINK_REGEX.findAll(text)
    .map { it.value.trimEnd('.', ',', ';', ':', ')', ']', '!') }
    .filter(::isSafeNewsLink)
    .distinct()
    .toList()

/** Rejects script schemes, credentials, host-less URLs and non-standard HTTP ports. */
internal fun isSafeNewsLink(value: String): Boolean {
    val uri = runCatching { java.net.URI(value.trim()) }.getOrNull() ?: return false
    return uri.scheme.equals("https", ignoreCase = true) &&
        !uri.host.isNullOrBlank() &&
        uri.rawUserInfo == null &&
        (uri.port == -1 || uri.port == 443)
}

private fun decodeNewsHtmlEntities(value: String): String {
    val namedEntities = mapOf(
        "amp" to "&",
        "lt" to "<",
        "gt" to ">",
        "quot" to "\\\"",
        "apos" to "'",
        "nbsp" to " ",
        "ndash" to "–",
        "mdash" to "—",
        "hellip" to "…",
        "laquo" to "«",
        "raquo" to "»",
        "lsquo" to "‘",
        "rsquo" to "’",
        "ldquo" to "“",
        "rdquo" to "”",
        "copy" to "©",
        "reg" to "®",
        "trade" to "™"
    )
    val entityPattern = Regex("&(#x[0-9a-fA-F]+|#[0-9]+|[A-Za-z][A-Za-z0-9]+);")
    return entityPattern.replace(value) { match ->
        val token = match.groupValues[1]
        when {
            token.startsWith("#x", ignoreCase = true) ->
                token.drop(2).toIntOrNull(16)?.let(::htmlCodePointToString) ?: match.value
            token.startsWith("#") ->
                token.drop(1).toIntOrNull()?.let(::htmlCodePointToString) ?: match.value
            else -> namedEntities[token] ?: match.value
        }
    }
}

private fun htmlCodePointToString(codePoint: Int): String {
    if (codePoint !in 0..0x10FFFF || codePoint in 0xD800..0xDFFF) return "\uFFFD"
    return String(Character.toChars(codePoint))
}
