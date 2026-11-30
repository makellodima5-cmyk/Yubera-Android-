package com.yubera.app.features.profile

import com.yubera.app.core.catalog.AnimeCatalogItem
import java.util.Random

private const val MILLIS_PER_UTC_HOUR = 3_600_000L

/**
 * UTC hour number. Using the same time-zone boundary prevents different local
 * time zones from rotating a shared collection cover at different hours.
 */
internal fun collectionCoverUtcHour(epochMillis: Long): Long =
    Math.floorDiv(epochMillis, MILLIS_PER_UTC_HOUR)

/**
 * Picks a deterministic hourly cover shared by every client with the same
 * collection ID and anime membership. A stable seeded permutation means
 * consecutive UTC hours select different items whenever at least two are
 * available, without storing per-device state.
 */
internal fun selectCollectionCoverId(
    collectionId: String,
    availableIds: List<String>,
    nowEpochMillis: Long
): String? {
    val uniqueIds = availableIds.distinct().sorted()
    if (uniqueIds.isEmpty()) return null
    if (uniqueIds.size == 1) return uniqueIds.single()

    val shuffled = uniqueIds.toMutableList()
    val random = Random(collectionId.hashCode().toLong())
    for (index in shuffled.lastIndex downTo 1) {
        val swapIndex = random.nextInt(index + 1)
        val current = shuffled[index]
        shuffled[index] = shuffled[swapIndex]
        shuffled[swapIndex] = current
    }
    val hourIndex = Math.floorMod(collectionCoverUtcHour(nowEpochMillis), shuffled.size.toLong()).toInt()
    return shuffled[hourIndex]
}

internal fun chooseCollectionCover(
    collectionId: String,
    animeIds: List<String>,
    catalog: List<AnimeCatalogItem>,
    nowEpochMillis: Long
): String? {
    val membership = animeIds.toHashSet()
    val availablePosterIds = catalog.asSequence()
        .filter { it.id in membership && !it.posterUrl.isNullOrBlank() }
        .map(AnimeCatalogItem::id)
        .toList()
    return selectCollectionCoverId(collectionId, availablePosterIds, nowEpochMillis)
}

/**
 * Compose key for collection-cover selection. A newly loaded catalog item or
 * poster URL must invalidate the previous null/placeholder cover selection.
 */
internal fun collectionCoverCatalogKey(catalog: List<AnimeCatalogItem>): List<Pair<String, String?>> =
    catalog.map { it.id to it.posterUrl }

internal data class CollectionCoverSelection(
    val animeId: String,
    val selectedAtEpochMillis: Long,
    val membershipKey: String
)

internal data class CollectionCoverResolution(
    val selection: CollectionCoverSelection?,
    val shouldPersist: Boolean
)

internal fun collectionCoverMembershipKey(animeIds: List<String>): String =
    animeIds.distinct().sorted().joinToString(",")

/**
 * Resolves a locally cached cover selection. A valid selection is reused for
 * the rest of its UTC hour and while the device is offline. A new selection
 * is committed only when the catalog currently has a poster candidate.
 */
internal fun resolveCollectionCoverSelection(
    collectionId: String,
    animeIds: List<String>,
    catalog: List<AnimeCatalogItem>,
    nowEpochMillis: Long,
    savedSelection: CollectionCoverSelection?
): CollectionCoverResolution {
    val membershipKey = collectionCoverMembershipKey(animeIds)
    val savedIsMember = savedSelection != null && savedSelection.animeId in animeIds
    val sameMembership = savedSelection?.membershipKey == membershipKey
    val sameUtcHour = savedSelection != null &&
        collectionCoverUtcHour(savedSelection.selectedAtEpochMillis) == collectionCoverUtcHour(nowEpochMillis)

    if (savedSelection != null && savedIsMember && sameMembership && sameUtcHour) {
        return CollectionCoverResolution(savedSelection, shouldPersist = false)
    }

    val candidateId = chooseCollectionCover(collectionId, animeIds, catalog, nowEpochMillis)
    if (candidateId != null) {
        val next = CollectionCoverSelection(candidateId, nowEpochMillis, membershipKey)
        return CollectionCoverResolution(next, shouldPersist = next != savedSelection)
    }

    // Offline or an incomplete catalog must not discard a previously selected
    // cover. A stale membership key is harmless while the saved ID is still a member.
    if (savedSelection != null && savedIsMember) {
        return CollectionCoverResolution(savedSelection, shouldPersist = false)
    }
    return CollectionCoverResolution(null, shouldPersist = false)
}
