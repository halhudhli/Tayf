package com.nuvio.app.features.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.nuvio.app.features.luxo.lx
import com.nuvio.app.features.luxo.luxoLiteMode
import nuvio.composeapp.generated.resources.Res
import nuvio.composeapp.generated.resources.tayf_studio_clean
import nuvio.composeapp.generated.resources.tayf_studio_cosmic
import org.jetbrains.compose.resources.imageResource

private fun studioStage(time: Float, from: Float, to: Float) = ((time - from) / (to - from)).coerceIn(0f, 1f)

/** Approved artwork stays fixed. Only spectral light, reflections and entrance opacity move. */
@Composable
internal fun TayfStudioSplashScene(settings: SplashSettings, replayKey: Int, cosmic: Boolean) {
    val image = imageResource(if (cosmic) Res.drawable.tayf_studio_cosmic else Res.drawable.tayf_studio_clean)
    val progress = remember(replayKey, cosmic) { Animatable(0f) }
    val artworkReady = image.width > 1 && image.height > 1
    LaunchedEffect(replayKey, cosmic, artworkReady) {
        if (artworkReady) progress.animateTo(1f, tween(TAYF_INTRO_DURATION_MS, easing = LinearEasing))
    }
    val lite = remember { luxoLiteMode() }
    val description = if (cosmic) lx("طيف — افتتاحية فضائية متحركة", "Tayf — animated cosmic intro")
        else lx("طيف — افتتاحية ضوئية متحركة", "Tayf — animated light intro")
    val route = remember(image) {
        val w = image.width.toFloat()
        val h = image.height.toFloat()
        Path().apply {
            moveTo(w * .05f, h * .608f)
            cubicTo(-w * .03f, h * .53f, w * .13f, h * .434f, w * .40f, h * .36f)
            cubicTo(w * .56f, h * .306f, w * .72f, h * .298f, w * .84f, h * .322f)
            cubicTo(w * .91f, h * .328f, w * .96f, h * .343f, w * .985f, h * .355f)
        }
    }
    val measure = remember(route) { PathMeasure().apply { setPath(route, false) } }
    val trail = remember { Path() }
    // Use the approved pixels themselves as a luminance mask; no substitute glyphs or font.
    val wordMask = remember {
        ColorFilter.colorMatrix(ColorMatrix(floatArrayOf(
            0f, 0f, 0f, 0f, 255f,
            0f, 0f, 0f, 0f, 255f,
            0f, 0f, 0f, 0f, 255f,
            .2126f, .7152f, .0722f, 0f, -40f,
        )))
    }
    val revealShade = remember {
        ColorFilter.colorMatrix(ColorMatrix(floatArrayOf(
            0f, 0f, 0f, 0f, 0f,
            0f, 0f, 0f, 0f, 0f,
            0f, 0f, 0f, 0f, 0f,
            .34016f, 1.14432f, .11552f, 0f, -20f,
        )))
    }
    val reflectionPaint = remember { Paint() }
    Canvas(Modifier.fillMaxSize().background(Color.Black).safeDrawingPadding().semantics { contentDescription = description }) {
        if (!artworkReady) return@Canvas
        val frame = tayfStudioFrame(size.width, size.height, image.width, image.height, settings.logoScale)
        if (frame.width <= 0f) return@Canvas
        val t = progress.value
        val railWidth = (size.width * .28f).coerceAtMost(200f)
        val railY = size.height - 24f
        val railStart = (size.width - railWidth) / 2f
        drawLine(Color.White.copy(alpha = .09f), Offset(railStart, railY), Offset(railStart + railWidth, railY), strokeWidth = 2f)
        drawLine(Brush.horizontalGradient(listOf(TayfPurple, TayfCyan)), Offset(railStart, railY),
            Offset(railStart + railWidth * t.coerceIn(0f, 1f), railY), strokeWidth = 2f)
        val entrance = studioStage(t, 0f, .16f)
        val motion = studioStage(t, .06f, .20f) * (1f - studioStage(t, .82f, .96f))
        val w = image.width.toFloat()
        val h = image.height.toFloat()
        clipRect {
            withTransform({
                translate(frame.left, frame.top)
                scale(frame.width / w, frame.width / w, pivot = Offset.Zero)
            }) {
                drawImage(image, alpha = entrance)
                val nameReveal = studioStage(t, .18f, .64f)
                if (nameReveal < 1f) clipRect(w * .13f, h * .37f, w * .88f, h * .59f) {
                    drawImage(image, alpha = entrance * (1f - nameReveal), colorFilter = revealShade)
                }
                val captionReveal = studioStage(t, .70f, .94f)
                if (captionReveal < 1f) clipRect(w * .24f, h * .594f, w * .78f, h * .67f) {
                    drawImage(image, alpha = entrance * (1f - captionReveal), colorFilter = revealShade)
                }
                if (!settings.showTagline) {
                    drawRect(Color.Black, topLeft = Offset(w * .24f, h * .63f), size = Size(w * .54f, h * .04f))
                }
                if (motion > 0f) {
                    val streams = if (lite) 1 else (2 * settings.density).toInt().coerceIn(1, 3)
                    repeat(streams) { index ->
                        val travel = studioStage(t * settings.speed, .08f + index * .15f, .72f + index * .15f)
                        val start = (travel - .22f).coerceAtLeast(0f) * measure.length
                        val end = travel * measure.length
                        if (end > start) {
                            trail.reset()
                            measure.getSegment(start, end, trail, startWithMoveTo = true)
                            val head = measure.getPosition(end)
                            val tail = measure.getPosition(start)
                            val color = if (index % 2 == 0) lerp(TayfCyan, TayfPurple, travel) else lerp(TayfPurple, TayfCyan, travel)
                            val brush = Brush.linearGradient(listOf(color.copy(alpha = 0f), color, Color.White), tail, head)
                            if (settings.glow && !lite) drawPath(trail, brush, alpha = .10f * motion, style = Stroke(width = 32f))
                            drawPath(trail, brush, alpha = .30f * motion, style = Stroke(width = 10f))
                            drawPath(trail, brush, alpha = .90f * motion, style = Stroke(width = 3f))
                            if (settings.glow) drawCircle(
                                Brush.radialGradient(listOf(Color.White.copy(alpha = .60f * motion), color.copy(alpha = .20f * motion), Color.Transparent), head, 24f),
                                radius = 24f, center = head,
                            )
                        }
                    }
                    if (settings.flowingLetters && t in 0.25f..0.88f) {
                        val bounds = Rect(w * .13f, h * .37f, w * .88f, h * .59f)
                        val sweep = w * (1.1f - studioStage(t, .25f, .88f) * 1.25f)
                        reflectionPaint.alpha = .32f * motion
                        clipRect(bounds.left, bounds.top, bounds.right, bounds.bottom) {
                            drawIntoCanvas { canvas ->
                                canvas.saveLayer(bounds, reflectionPaint)
                                try {
                                    drawImage(image, colorFilter = wordMask)
                                    drawRect(Brush.horizontalGradient(
                                        listOf(Color.Transparent, TayfPurple, Color.White, TayfCyan, Color.Transparent), sweep - w * .10f, sweep + w * .10f),
                                        size = Size(w, h), blendMode = BlendMode.SrcIn)
                                } finally { canvas.restore() }
                            }
                        }
                    }
                }
                // Feather the portrait art into wide black viewports without cropping the word.
                drawRect(Brush.horizontalGradient(listOf(Color.Black, Color.Transparent), 0f, w * .035f), size = Size(w * .035f, h))
                drawRect(Brush.horizontalGradient(listOf(Color.Transparent, Color.Black), w * .965f, w),
                    topLeft = Offset(w * .965f, 0f), size = Size(w * .035f, h))
            }
        }
    }
}
