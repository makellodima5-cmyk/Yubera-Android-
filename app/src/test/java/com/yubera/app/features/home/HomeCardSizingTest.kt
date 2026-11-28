package com.yubera.app.features.home

import org.junit.Assert.assertEquals
import org.junit.Test

class HomeCardSizingTest {
    @Test
    fun homePosterWidthMatchesCatalogTwoColumnGridAtCommonPhoneWidths() {
        assertEquals(162, homeAnimeTileWidthDp(360))
        assertEquals(177, homeAnimeTileWidthDp(390))
        assertEquals(192, homeAnimeTileWidthDp(420))
    }

    @Test
    fun narrowScreenKeepsCardsUsable() {
        assertEquals(120, homeAnimeTileWidthDp(240))
    }
}
