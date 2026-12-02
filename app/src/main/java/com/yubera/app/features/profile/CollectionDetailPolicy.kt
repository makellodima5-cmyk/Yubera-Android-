package com.yubera.app.features.profile

import com.yubera.app.core.catalog.AnimeCatalogItem
import com.yubera.app.data.auth.YuberaCollectionItem

/** Resolve collection IDs to catalog records without changing the order returned by the API. */
fun resolveCollectionAnime(
    items: List<YuberaCollectionItem>,
    catalog: List<AnimeCatalogItem>
): List<AnimeCatalogItem> {
    val catalogById = catalog.associateBy(AnimeCatalogItem::id)
    return items
        .sortedWith(compareBy<YuberaCollectionItem> { it.position }.thenBy { it.added_at.orEmpty() })
        .mapNotNull { item -> catalogById[item.anime_id] }
}
