package com.nuvio.app.features.splash

import kotlinx.serialization.Serializable

@Serializable
enum class SplashBackgroundStyle { MAWJ, STARS, WAVES, PARTICLES, GRADIENT, SOLID, AURORA_RIBBONS, FILM, CURTAIN, NEON, PROJECTOR, SPOTLIGHTS, FILM_LEADER, RAIN, BOKEH, WARP, OLD_FILM }

@Serializable
enum class SplashLogoAnimation { FADE, ZOOM, PULSE, NONE, SLIDE_UP, DROP, FLIP, SPIN, FLICKER }

@Serializable
enum class SplashLogoVariant { SILVER, ORIGINAL, GOLD, ROSE_GOLD, COPPER, EMERALD, ARCTIC_BLUE, GRAPHITE }

@Serializable
enum class SplashLogoFont { MAWJ, DEFAULT, CINZEL, BEBAS, BARLOW, POPPINS }

@Serializable
data class SplashSettings(
    val enabled: Boolean = true,
    val style: SplashBackgroundStyle = SplashBackgroundStyle.MAWJ,
    /** 0xRRGGBB */
    val backgroundColor: Int = 0x0B0D18,
    /** 0xRRGGBB — colour of stars / waves / particles / gradient accent. */
    val accentColor: Int = 0xA78BFA,
    val logoVariant: SplashLogoVariant = SplashLogoVariant.ORIGINAL,
    /** DEFAULT shows the image wordmark; the others write "Tayf" in that font. */
    val logoFont: SplashLogoFont = SplashLogoFont.DEFAULT,
    /** 0xRRGGBB — colour of the written "Tayf". */
    val logoTextColor: Int = 0xE8E8EC,
    val logoAnimation: SplashLogoAnimation = SplashLogoAnimation.ZOOM,
    /** Multiplier of the default logo width. */
    val logoScale: Float = 1f,
    /** Animation speed multiplier. */
    val speed: Float = 1f,
    /** Number of stars / particles / waves multiplier. */
    val density: Float = 1f,
    val glow: Boolean = true,
    val durationMs: Int = DEFAULT_DURATION_MS,
    /** Luxo: a tap on the splash skips it. */
    val tapToSkip: Boolean = true,
    /** Luxo: end early (after 1.5 s) when the app is already ready. */
    val shortenWhenReady: Boolean = false,
    /** Luxo: the colours flow inside the letters of the written logo. */
    val flowingLetters: Boolean = true,
    /** Applies only to the Tayf cinematic family; legacy background settings stay intact. */
    val tayfIntro: TayfIntroVariant = TayfIntroVariant.COSMIC,
    val showTagline: Boolean = true,
) {
    companion object {
        const val DEFAULT_DURATION_MS = 5000
        const val MIN_DURATION_MS = 2000
        const val MAX_DURATION_MS = 10000
    }
}

