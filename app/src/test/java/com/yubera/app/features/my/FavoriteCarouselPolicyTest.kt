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

        assertEquals(0.86f, near.scale, 0.0001f)
        assertEquals(16f, near.rotation, 0.0001f)
        assertEquals(1.6f, near.blur, 0.0001f)
        assertEquals(0.78f, near.alpha, 0.0001f)
        assertEquals(-108f, near.translationXdp, 0.0001f)

        assertEquals(0.72f, far.scale, 0.0001f)
        assertEquals(32f, far.rotation, 0.0001f)
        assertEquals(3.2f, far.blur, 0.0001f)
        assertEquals(0.56f, far.alpha, 0.0001f)
        assertEquals(-216f, far.translationXdp, 0.0001f)
    }

    @Test
    fun reducedMotionKeepsDepthHierarchyWithoutBlurAndWithReducedRotation() {
        val near = favoriteCarouselVisual(1f, motionAllowed = false)
        val far = favoriteCarouselVisual(2f, motionAllowed = false)

        assertEquals(0.86f, near.scale, 0.0001f)
        assertEquals(-2f, near.rotation, 0.0001f)
        assertEquals(0f, near.blur, 0.0001f)
        assertEquals(0.78f, near.alpha, 0.0001f)
        assertEquals(0.72f, far.scale, 0.0001f)
        assertEquals(-4f, far.rotation, 0.0001f)
        assertEquals(0f, far.blur, 0.0001f)
        assertEquals(0.56f, far.alpha, 0.0001f)
    }

    @Test
    fun carouselDepthValuesStayWithinReadableBounds() {
        val distant = favoriteCarouselVisual(4f, motionAllowed = true)
        assertEquals(0.58f, distant.scale, 0.0001f)
        assertEquals(4f, distant.blur, 0.0001f)
        assertEquals(0.24f, distant.alpha, 0.0001f)
    }
}
