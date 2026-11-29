package com.yubera.app.features.home

import com.yubera.app.core.catalog.AnimeCatalogItem

internal object RandomAnimeSelectionPolicy {
    fun choose(candidates: List<AnimeCatalogItem>, previousId: String?): AnimeCatalogItem? {
        val available = candidates
            .asSequence()
            .filter { it.title.isNotBlank() && !it.posterUrl.isNullOrBlank() }
            .distinctBy(AnimeCatalogItem::id)
            .toList()
        if (available.isEmpty()) return null
        val alternatives = available.filterNot { it.id == previousId }
        return (alternatives.ifEmpty { available }).random()
    }
}
