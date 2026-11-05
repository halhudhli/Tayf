package com.nuvio.app.features.splash

import kotlinx.serialization.json.Json
import kotlin.random.Random
import kotlin.test.*

class TayfIntroTest {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    @Test fun `existing saved settings keep their values and default to the original Tayf scene`() {
        val saved = """{"style":"MAWJ","accentColor":11259375,"tapToSkip":false,"durationMs":5000,"unknownOldOption":true}"""
        val settings = json.decodeFromString<SplashSettings>(saved)
        assertEquals(TayfIntroVariant.PRISM, settings.tayfIntro)
        assertEquals(11259375, settings.accentColor)
        assertFalse(settings.tapToSkip)
        assertTrue(settings.showTagline)
    }

    @Test fun `all new selections and tagline preferences survive serialization`() {
        TayfIntroVariant.entries.forEach { variant ->
            val settings = SplashSettings(tayfIntro = variant, showTagline = false)
            val restored = json.decodeFromString<SplashSettings>(json.encodeToString(SplashSettings.serializer(), settings))
            assertEquals(settings, restored)
        }
    }

    @Test fun `random launch selection covers concrete scenes without immediate repetition`() {
        val random = Random(91)
        var previous: TayfIntroVariant? = null
        val seen = mutableSetOf<TayfIntroVariant>()
        repeat(300) {
            val selected = chooseTayfIntro(TayfIntroVariant.RANDOM, previous, random)
            assertNotEquals(TayfIntroVariant.RANDOM, selected)
            assertNotEquals(previous, selected)
            seen += selected
            previous = selected
        }
        assertEquals(setOf(TayfIntroVariant.PRISM, TayfIntroVariant.ORBIT, TayfIntroVariant.HORIZON, TayfIntroVariant.CONSTELLATION), seen)
    }

    @Test fun `a fixed selection stays fixed even if it was shown previously`() {
        TayfIntroVariant.entries.filter { it != TayfIntroVariant.RANDOM }.forEach { variant ->
            repeat(8) { assertEquals(variant, chooseTayfIntro(variant, variant, Random(it))) }
        }
    }

    @Test fun `every Tayf choice keeps five seconds and cannot shorten itself when ready`() {
        TayfIntroVariant.entries.forEach { variant ->
            listOf(2000, 10000).forEach { duration ->
                val settings = SplashSettings(tayfIntro = variant, durationMs = duration, shortenWhenReady = true)
                assertEquals(5000L, settings.effectiveIntroDurationMs())
                assertFalse(settings.canShortenIntro)
            }
        }
    }

    @Test fun `disabled launch screens stay disabled for all new choices`() {
        TayfIntroVariant.entries.forEach { variant ->
            assertEquals(0L, SplashSettings(enabled = false, tayfIntro = variant).effectiveIntroDurationMs())
        }
    }

    @Test fun `legacy backgrounds retain their timing and early-ready preference`() {
        SplashBackgroundStyle.entries.filter { it != SplashBackgroundStyle.MAWJ }.forEach { style ->
            val settings = SplashSettings(style = style, durationMs = 3500, shortenWhenReady = true)
            val restored = json.decodeFromString<SplashSettings>(json.encodeToString(SplashSettings.serializer(), settings))
            assertEquals(3500L, restored.effectiveIntroDurationMs())
            assertTrue(restored.canShortenIntro)
        }
    }
}
