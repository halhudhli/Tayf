package com.nuvio.app.features.splash

internal data class TayfStudioFrame(val left: Float, val top: Float, val width: Float, val height: Float)

/** Fit the approved portrait art while protecting its wordmark and caption on wide tablets. */
internal fun tayfStudioFrame(viewWidth: Float, viewHeight: Float, artWidth: Int, artHeight: Int, logoScale: Float): TayfStudioFrame {
    if (viewWidth <= 0f || viewHeight <= 0f || artWidth <= 0 || artHeight <= 0) return TayfStudioFrame(0f, 0f, 0f, 0f)
    val preferred = minOf(viewWidth * .94f, viewHeight * 1.34f) * logoScale.coerceIn(.5f, 1.8f)
    val width = minOf(preferred, viewWidth * 1.2f, viewHeight * 1.55f)
    val height = width * artHeight / artWidth
    return TayfStudioFrame((viewWidth - width) / 2f, (viewHeight - height) / 2f, width, height)
}
