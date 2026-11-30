package com.yubera.app.features.profile

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.yubera.app.core.catalog.AnimeCatalogItem
import com.yubera.app.data.auth.YuberaCollectionSummary

private const val COLLECTION_COVER_PREFERENCES = "yubera_collection_cover_selections"

/**
 * Shared by profile preview and All Collections so the same personal
 * collection keeps one locally persisted poster selection across screens,
 * process restarts and temporary offline periods.
 */
@Composable
internal fun rememberCollectionCoverIds(
    collections: List<YuberaCollectionSummary>,
    catalog: List<AnimeCatalogItem>,
    coverHour: Long
): Map<String, String?> {
    val context = LocalContext.current.applicationContext
    val preferences = remember(context) {
        context.getSharedPreferences(COLLECTION_COVER_PREFERENCES, android.content.Context.MODE_PRIVATE)
    }
    var coverIds by remember { mutableStateOf<Map<String, String?>>(emptyMap()) }

    LaunchedEffect(
        collections.map { it.id to it.animeIds },
        collectionCoverCatalogKey(catalog),
        coverHour
    ) {
        val now = System.currentTimeMillis()
        val resolved = LinkedHashMap<String, String?>()
        collections.forEach { collection ->
            val idKey = "anime:${collection.id}"
            val timeKey = "selectedAt:${collection.id}"
            val membershipKey = "membership:${collection.id}"
            val savedId = preferences.getString(idKey, null)
            val savedAt = preferences.getLong(timeKey, Long.MIN_VALUE)
            val savedMembership = preferences.getString(membershipKey, null)
            val saved = if (savedId != null && savedAt != Long.MIN_VALUE && savedMembership != null) {
                CollectionCoverSelection(savedId, savedAt, savedMembership)
            } else null
            val resolution = resolveCollectionCoverSelection(
                collectionId = collection.id,
                animeIds = collection.animeIds,
                catalog = catalog,
                nowEpochMillis = now,
                savedSelection = saved
            )
            val selection = resolution.selection
            resolved[collection.id] = selection?.animeId
            if (resolution.shouldPersist && selection != null) {
                preferences.edit()
                    .putString(idKey, selection.animeId)
                    .putLong(timeKey, selection.selectedAtEpochMillis)
                    .putString(membershipKey, selection.membershipKey)
                    .apply()
            }
        }
        coverIds = resolved
    }
    return coverIds
}
