package com.nuvio.app.features.splash

internal data class TayfPortalMotion(val emblem: Float, val word: Float, val caption: Float, val orbitDegrees: Float)

/** Deterministic five-second choreography, independent of device refresh rate. */
internal fun tayfPortalMotion(elapsedMs: Long): TayfPortalMotion {
    val t = elapsedMs.coerceIn(0, 5000) / 5000f
    fun stage(start: Float, end: Float): Float {
        val x = ((t - start) / (end - start)).coerceIn(0f, 1f)
        return x * x * (3f - 2f * x)
    }
    return TayfPortalMotion(stage(.08f, .38f), stage(.36f, .65f), stage(.65f, .86f), 720f * stage(.05f, .80f))
}

/** Show the requested new entrance once; subsequent manual choices and opt-out survive. */
internal fun SplashSettings.withPortalIntro(alreadyApplied: Boolean): SplashSettings =
    if (alreadyApplied) this else copy(style = SplashBackgroundStyle.MAWJ, tayfIntro = TayfIntroVariant.PORTAL,
        durationMs = TAYF_INTRO_DURATION_MS, shortenWhenReady = false)
