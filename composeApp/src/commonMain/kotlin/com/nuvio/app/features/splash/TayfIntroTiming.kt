package com.nuvio.app.features.splash

internal const val TAYF_INTRO_DURATION_MS = 5_000

internal fun SplashSettings.effectiveIntroDurationMs(): Long = when {
    !enabled -> 0L
    style == SplashBackgroundStyle.MAWJ -> TAYF_INTRO_DURATION_MS.toLong()
    else -> durationMs.toLong()
}

internal val SplashSettings.canShortenIntro: Boolean
    get() = shortenWhenReady && style != SplashBackgroundStyle.MAWJ
