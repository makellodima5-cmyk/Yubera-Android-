package com.yubera.app.features.my

import org.junit.Assert.assertEquals
import org.junit.Test

class FavoriteCarouselPolicyTest {
    @Test fun emptyAndSingleFavoriteDoNotCreateDuplicateCards() {
        assertEquals(emptyList<Int>(), favoriteCarouselOffsets(0))
        assertEquals(listOf(0), favoriteCarouselOffsets(1))
    }

    @Test fun twoFavoritesShowExactlyTwoUniquePositions() {
        assertEquals(listOf(0, 1), favoriteCarouselOffsets(2))
    }

    @Test fun threeAndFourFavoritesShowThreeNearestCards() {
        assertEquals(listOf(-1, 0, 1), favoriteCarouselOffsets(3))
        assertEquals(listOf(-1, 0, 1), favoriteCarouselOffsets(4))
    }

    @Test
    fun removalPreservesCentralFavoriteWhenSideCardIsDeleted() {
        assertEquals(1, centerIndexAfterFavoriteRemoval(centerIndex = 2, removedIndex = 0, itemCount = 4))
        assertEquals(2, centerIndexAfterFavoriteRemoval(centerIndex = 2, removedIndex = 3, itemCount = 4))
    }

    @Test
    fun removingCentralFavoriteSelectsNeighborAndWrapsAtEnd() {
        assertEquals(2, centerIndexAfterFavoriteRemoval(centerIndex = 2, removedIndex = 2, itemCount = 4))
        assertEquals(0, centerIndexAfterFavoriteRemoval(centerIndex = 3, removedIndex = 3, itemCount = 4))
        assertEquals(0, centerIndexAfterFavoriteRemoval(centerIndex = 0, removedIndex = 0, itemCount = 1))
    }

    @Test fun largerListsShowFiveCards() {
        assertEquals(listOf(-2, -1, 0, 1, 2), favoriteCarouselOffsets(5))
        assertEquals(listOf(-2, -1, 0, 1, 2), favoriteCarouselOffsets(20))
    }

    @Test
    fun depthProgressivelyShrinksRotatesBlursAndFadesFarCards() {
        val center = favoriteCarouselVisual(0f, motionAllowed = true)
        val near = favoriteCarouselVisual(-1f, motionAllowed = true)
        val far = favoriteCarouselVisual(-2f, motionAllowed = true)

        assertEquals(1f, center.scale, 0.0001f)
        assertEquals(0f, center.rotation, 0.0001f)
        assertEquals(0f, center.blur, 0.0001f)
        assertEquals(1f, center.alpha, 0.0001f)

        assertEquals(0.8f, near.scale, 0.0001f)
        assertEquals(20f, near.rotation, 0.0001f)
        assertEquals(2.1f, near.blur, 0.0001f)
        assertEquals(0.82f, near.alpha, 0.0001f)

        assertEquals(0.6f, far.scale, 0.0001f)
        assertEquals(40f, far.rotation, 0.0001f)
        assertEquals(4.2f, far.blur, 0.0001f)
        assertEquals(0.64f, far.alpha, 0.0001f)
    }

    @Test
    fun reducedMotionKeepsDepthHierarchyWithoutBlurAndWithReducedRotation() {
        val near = favoriteCarouselVisual(1f, motionAllowed = false)
        val far = favoriteCarouselVisual(2f, motionAllowed = false)

        assertEquals(0.8f, near.scale, 0.0001f)
        assertEquals(-4f, near.rotation, 0.0001f)
        assertEquals(0f, near.blur, 0.0001f)
        assertEquals(0.82f, near.alpha, 0.0001f)
        assertEquals(0.6f, far.scale, 0.0001f)
        assertEquals(-8f, far.rotation, 0.0001f)
        assertEquals(0f, far.blur, 0.0001f)
        assertEquals(0.64f, far.alpha, 0.0001f)
    }

    @Test
    fun carouselDepthValuesStayWithinReadableBounds() {
        val distant = favoriteCarouselVisual(4f, motionAllowed = true)
        assertEquals(0.48f, distant.scale, 0.0001f)
        assertEquals(5f, distant.blur, 0.0001f)
        assertEquals(0.28f, distant.alpha, 0.0001f)
    }
}
