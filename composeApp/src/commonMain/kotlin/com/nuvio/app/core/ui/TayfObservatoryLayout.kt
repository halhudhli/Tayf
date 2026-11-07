package com.nuvio.app.core.ui

/** Window metrics, not device names: split-screen tablets must behave like phones. */
internal data class TayfObservatoryLayout(
    val horizontalInset: Int,
    val railWidth: Int,
    val useRail: Boolean,
    val useTwoPanes: Boolean,
    val minimumPosterWidth: Int,
)

internal fun tayfObservatoryLayout(widthDp: Float, fontScale: Float = 1f): TayfObservatoryLayout {
    val scale = fontScale.coerceIn(1f, 2.5f)
    val rail = widthDp >= 840f && widthDp / scale >= 560f
    val railWidth = 148
    val usable = widthDp - if (rail) railWidth else 0
    return TayfObservatoryLayout(
        horizontalInset = if (usable >= 1000f) 36 else if (usable >= 600f) 28 else 18,
        railWidth = railWidth,
        useRail = rail,
        useTwoPanes = usable / scale >= 720f,
        minimumPosterWidth = (116 * scale.coerceAtMost(1.45f)).toInt(),
    )
}
