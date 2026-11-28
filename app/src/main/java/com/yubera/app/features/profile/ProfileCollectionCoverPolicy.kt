package com.yubera.app.features.profile

import com.yubera.app.core.catalog.AnimeCatalogItem

/**
 * Compose key for collection-cover selection. A newly loaded catalog item or
 * poster URL must invalidate the previous null/placeholder cover selection.
 */
internal fun collectionCoverCatalogKey(catalog: List<AnimeCatalogItem>): List<Pair<String, String?>> =
    catalog.map { it.id to it.posterUrl }
