package com.nuvio.app.features.splash

import kotlinx.serialization.json.Json
import kotlin.random.Random
import kotlin.test.*

class TayfIntroTest {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    @Test fun `existing saved settings keep their values and use the requested portal by default`() {
        val saved = """{"style":"MAWJ","accentColor":11259375,"tapToSkip":false,"durationMs":5000,"unknownOldOption":true}"""
        val settings = json.decodeFromString<SplashSettings>(saved)
        assertEquals(TayfIntroVariant.PORTAL, settings.tayfIntro)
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
        assertEquals(setOf(TayfIntroVariant.PORTAL, TayfIntroVariant.PRISM, TayfIntroVariant.ORBIT, TayfIntroVariant.HORIZON, TayfIntroVariant.CONSTELLATION, TayfIntroVariant.COSMIC, TayfIntroVariant.STUDIO), seen)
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

    @Test fun `approved cosmic migration runs once and preserves disabled and skip preferences`() {
        val previous = SplashSettings(enabled = false, tapToSkip = false, tayfIntro = TayfIntroVariant.ORBIT,
            style = SplashBackgroundStyle.STARS, durationMs = 8000, shortenWhenReady = true, showTagline = false)
        val upgraded = previous.withApprovedStudioIntro(alreadyApplied = false)
        assertEquals(TayfIntroVariant.COSMIC, upgraded.tayfIntro)
        assertEquals(SplashBackgroundStyle.MAWJ, upgraded.style)
        assertFalse(upgraded.enabled)
        assertFalse(upgraded.tapToSkip)
        assertFalse(upgraded.showTagline)
        assertEquals(5000, upgraded.durationMs)
        assertFalse(upgraded.shortenWhenReady)
        assertEquals(previous, previous.withApprovedStudioIntro(alreadyApplied = true))
    }

    @Test fun `clean original and all previous intro choices remain selectable after migration`() {
        val choices = setOf(TayfIntroVariant.PORTAL, TayfIntroVariant.COSMIC, TayfIntroVariant.STUDIO, TayfIntroVariant.PRISM,
            TayfIntroVariant.ORBIT, TayfIntroVariant.HORIZON, TayfIntroVariant.CONSTELLATION, TayfIntroVariant.RANDOM)
        assertEquals(choices, tayfIntroOptions.toSet())
        val changed = SplashSettings().withApprovedStudioIntro(false).copy(tayfIntro = TayfIntroVariant.STUDIO)
        assertEquals(TayfIntroVariant.STUDIO, changed.withApprovedStudioIntro(true).tayfIntro)
    }

    @Test fun `approved artwork keeps the full word and caption within phone and tablet viewports`() {
        val viewports = listOf(320f to 568f, 390f to 844f, 600f to 960f, 1280f to 720f, 1600f to 900f, 844f to 390f)
        viewports.forEach { (width, height) ->
            listOf(.5f, 1f, 1.8f).forEach { scale ->
                val frame = tayfStudioFrame(width, height, 941, 1671, scale)
                assertTrue(frame.left + frame.width * .13f >= 0f)
                assertTrue(frame.left + frame.width * .88f <= width)
                assertTrue(frame.top + frame.height * .37f >= 0f)
                assertTrue(frame.top + frame.height * .67f <= height)
            }
        }
        assertEquals(TayfStudioFrame(0f, 0f, 0f, 0f), tayfStudioFrame(0f, 0f, 941, 1671, 1f))
    }

}
