package com.yubera.app.features.profile

import com.yubera.app.data.auth.YuberaCollectionSummary
import org.junit.Assert.assertEquals
import org.junit.Test

class ProfileCounterPolicyTest {
    @Test
    fun countsEveryCollectionAndTitleButOnlyPublicCollectionLikes() {
        val collections = listOf(
            YuberaCollectionSummary(
                id = "public-1", title = "Public", description = "", is_public = 1, title_count = 2,
                animeIds = listOf("a", "b"), like_count = 7
            ),
            YuberaCollectionSummary(
                id = "private-1", title = "Private", description = "", is_public = 0, title_count = 1,
                animeIds = listOf("b"), like_count = 99
            ),
            YuberaCollectionSummary(
                id = "public-2", title = "Public 2", description = "", is_public = 1, title_count = 1,
                animeIds = listOf("c"), like_count = 3
            )
        )

        assertEquals(ProfileCounterSummary(3, 4, 10), profileCounterSummary(collections))
    }

    @Test
    fun fallsBackToPerCollectionTitleCountWhenIdsAreNotIncluded() {
        val collection = YuberaCollectionSummary(
            id = "public", title = "Public", description = "", is_public = 1,
            title_count = 5, animeIds = emptyList(), like_count = 1
        )
        assertEquals(ProfileCounterSummary(1, 5, 1), profileCounterSummary(listOf(collection)))
    }

    @Test
    fun emptyCollectionsProduceZeroCounters() {
        assertEquals(ProfileCounterSummary(0, 0, 0), profileCounterSummary(emptyList()))
    }
}
