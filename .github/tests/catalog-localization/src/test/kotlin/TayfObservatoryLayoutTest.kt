package com.nuvio.app.core.ui

import kotlin.test.*

class TayfObservatoryLayoutTest {
    @Test fun `a narrow phone keeps space for content instead of a rail`() {
        val window = tayfObservatoryLayout(320f)
        assertFalse(window.useRail)
        assertFalse(window.useTwoPanes)
        assertTrue(320 - window.horizontalInset * 2 >= window.minimumPosterWidth * 2)
    }

    @Test fun `tablet split screen returns to phone navigation`() {
        assertTrue(tayfObservatoryLayout(1200f).useRail)
        assertFalse(tayfObservatoryLayout(600f).useRail)
        assertFalse(tayfObservatoryLayout(600f).useTwoPanes)
    }

    @Test fun `two panes require room after accounting for navigation`() {
        val smallTablet = tayfObservatoryLayout(840f)
        assertTrue(smallTablet.useRail)
        assertFalse(smallTablet.useTwoPanes)
        assertTrue(tayfObservatoryLayout(1000f).useTwoPanes)
    }

    @Test fun `large text removes cramped rail and side by side layouts`() {
        val window = tayfObservatoryLayout(840f, 2f)
        assertFalse(window.useRail)
        assertFalse(window.useTwoPanes)
        assertTrue(window.minimumPosterWidth > tayfObservatoryLayout(840f).minimumPosterWidth)
    }

    @Test fun `large text can keep a rail without forcing two panes`() {
        val window = tayfObservatoryLayout(1200f, 1.5f)
        assertTrue(window.useRail)
        assertFalse(window.useTwoPanes)
    }

    @Test fun `accessibility text never shrinks poster targets below normal`() {
        for (width in listOf(320f, 393f, 600f, 840f, 1200f)) {
            val baseline = tayfObservatoryLayout(width)
            for (scale in listOf(.85f, 1f, 1.3f, 2f, 3f)) {
                assertTrue(tayfObservatoryLayout(width, scale).minimumPosterWidth >= baseline.minimumPosterWidth)
            }
        }
    }
}
