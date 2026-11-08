package com.nuvio.app.features.splash
import kotlin.test.*

class TayfPortalMotionTest {
    @Test fun `symbol becomes visible before lettering and caption`() {
        assertTrue(tayfPortalMotion(1200).emblem > 0f)
        assertEquals(0f, tayfPortalMotion(1200).word)
        assertEquals(0f, tayfPortalMotion(2500).caption)
        assertTrue(tayfPortalMotion(3800).caption > 0f)
    }
    @Test fun `all stages settle before the five second handoff`() {
        val m = tayfPortalMotion(5000)
        assertEquals(1f, m.emblem); assertEquals(1f, m.word); assertEquals(1f, m.caption)
        assertEquals(720f, m.orbitDegrees)
        assertEquals(m, tayfPortalMotion(9000))
        assertEquals(tayfPortalMotion(0), tayfPortalMotion(-100))
    }
    @Test fun `every frame stays bounded and monotonic at different frame rates`() {
        for (step in listOf(8, 16, 33)) {
            var old = tayfPortalMotion(0)
            for (ms in 0..5000 step step) {
                val m = tayfPortalMotion(ms.toLong())
                assertTrue(m.emblem in old.emblem..1f); assertTrue(m.word in old.word..1f)
                assertTrue(m.caption in old.caption..1f); assertTrue(m.orbitDegrees in old.orbitDegrees..720f)
                old = m
            }
        }
    }
    @Test fun `one time design adoption preserves opt out and later manual choices`() {
        val before = SplashSettings(enabled = false, tapToSkip = false, showTagline = false, logoScale = .8f)
        val adopted = before.withPortalIntro(false)
        assertFalse(adopted.enabled); assertFalse(adopted.tapToSkip); assertFalse(adopted.showTagline)
        assertEquals(.8f, adopted.logoScale); assertEquals(5000L, adopted.copy(enabled = true).effectiveIntroDurationMs())
        val chosen = adopted.copy(tayfIntro = TayfIntroVariant.STUDIO)
        assertEquals(chosen, chosen.withPortalIntro(true))
    }
}
