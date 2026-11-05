package com.nuvio.app.features.splash

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class TayfIntroTimingTest {
    @Test
    fun `cinematic identity lasts five seconds even with an older saved duration`() {
        for (savedDuration in listOf(2000, 5000, 10000)) {
            assertEquals(5000L, SplashSettings(style = SplashBackgroundStyle.MAWJ, durationMs = savedDuration).effectiveIntroDurationMs())
        }
    }

    @Test
    fun `ready authentication cannot cut the cinematic reveal short`() {
        assertFalse(SplashSettings(style = SplashBackgroundStyle.MAWJ, shortenWhenReady = true).canShortenIntro)
    }

    @Test
    fun `disabled splash does not delay entry and alternative styles keep their settings`() {
        assertEquals(0L, SplashSettings(enabled = false).effectiveIntroDurationMs())
        val stars = SplashSettings(style = SplashBackgroundStyle.STARS, durationMs = 7200, shortenWhenReady = true)
        assertEquals(7200L, stars.effectiveIntroDurationMs())
        assertTrue(stars.canShortenIntro)
    }
}
