package com.yubera.app.features.profile

import com.yubera.app.data.auth.YuberaCollectionSummary

internal data class ProfileCounterSummary(
    val collectionCount: Int,
    val titleCount: Int,
    val publicLikes: Int
)

internal fun profileCounterSummary(collections: List<YuberaCollectionSummary>): ProfileCounterSummary =
    ProfileCounterSummary(
        collectionCount = collections.size,
        titleCount = collections.sumOf { maxOf(it.animeIds.size, it.title_count.coerceAtLeast(0)) },
        publicLikes = collections.filter { it.is_public == 1 }.sumOf { it.like_count.coerceAtLeast(0) }
    )
