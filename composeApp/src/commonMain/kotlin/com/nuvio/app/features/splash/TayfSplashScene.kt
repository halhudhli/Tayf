package com.nuvio.app.features.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nuvio.app.features.luxo.lx
import com.nuvio.app.features.luxo.luxoLiteMode
import kotlin.math.PI
import kotlin.math.sin

internal val TayfPurple = Color(0xFFA78BFA)
internal val TayfCyan = Color(0xFF67E8F9)
internal val TayfMidnight = Color(0xFF0B0D18)

private fun stage(time: Float, start: Float, end: Float): Float =
    ((time - start) / (end - start)).coerceIn(0f, 1f)

@Composable
internal fun rememberTayfWordmark(): Path = remember { PathParser().parsePathString(TAYF_WORDMARK_PATH).toPath() }

/** Complete shaped Arabic wordmark, shared by splash, headers and icon previews. */
@Composable
internal fun TayfBrandMark(
    modifier: Modifier = Modifier,
    phase: Float = 0f,
    glow: Boolean = true,
    accent: Color = TayfPurple,
    reveal: Float = 1f,
) {
    val word = rememberTayfWordmark()
    Canvas(modifier) {
        val factor = minOf(size.width / TAYF_WORDMARK_WIDTH, size.height / TAYF_WORDMARK_HEIGHT)
        withTransform({
            translate((size.width - TAYF_WORDMARK_WIDTH * factor) / 2f, (size.height - TAYF_WORDMARK_HEIGHT * factor) / 2f)
            scale(factor, factor, pivot = Offset.Zero)
        }) {
            clipRect(left = TAYF_WORDMARK_WIDTH * (1f - reveal.coerceIn(0f, 1f)), right = TAYF_WORDMARK_WIDTH,
                top = 0f, bottom = TAYF_WORDMARK_HEIGHT) {
                val brush = Brush.linearGradient(listOf(Color.White, accent, TayfCyan),
                    start = Offset(TAYF_WORDMARK_WIDTH * phase * .15f, 0f), end = Offset(TAYF_WORDMARK_WIDTH, TAYF_WORDMARK_HEIGHT))
                if (glow) translate(top = 7f) { drawPath(word, accent.copy(alpha = .15f)) }
                drawPath(word, brush)
            }
        }
    }
}

/** Five-second one-shot cinematic reveal; no isolated letter and no looping loading indicator. */
@Composable
internal fun TayfSplashScene(settings: SplashSettings, replayKey: Int) {
    val progress = remember(replayKey) { Animatable(0f) }
    LaunchedEffect(replayKey) { progress.animateTo(1f, tween(TAYF_INTRO_DURATION_MS, easing = LinearEasing)) }
    val word = rememberTayfWordmark()
    val lite = remember { luxoLiteMode() }
    val logoDescription = lx("شعار طيف", "Tayf logo")
    val t = progress.value
    val nameAlpha = stage(t, .50f, .80f)
    val settled = stage(t, .80f, 1f)
    BoxWithConstraints(Modifier.fillMaxSize().background(rgbColor(settings.backgroundColor)).safeDrawingPadding()) {
        val compact = maxHeight < 420.dp
        val width = minOf(maxWidth * .78f * settings.logoScale.coerceIn(.7f, 1.3f), maxWidth * .90f, 430.dp)
        val artworkHeight = minOf(width * .70f, maxHeight * .54f)
        Column(Modifier.align(Alignment.Center).fillMaxWidth().padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally) {
            Canvas(Modifier.width(width).height(artworkHeight).semantics { contentDescription = logoDescription }) {
                val accent = rgbColor(settings.accentColor)
                val lineIn = stage(t, 0f, .20f)
                val lineOut = 1f - stage(t, .20f, .38f)
                val mid = Offset(size.width / 2f, size.height * .58f)
                if (settings.glow) drawCircle(
                    Brush.radialGradient(listOf(accent.copy(alpha = .16f * lineIn), Color.Transparent), mid, size.width * .6f),
                    radius = size.width * .6f, center = mid)
                drawLine(Brush.horizontalGradient(listOf(Color.Transparent, TayfCyan, Color.White, accent, Color.Transparent)),
                    Offset(size.width * (.5f - .5f * lineIn), mid.y),
                    Offset(size.width * (.5f + .5f * lineIn), mid.y),
                    strokeWidth = 1.5.dp.toPx(), alpha = lineOut)
                val factor = minOf(size.width / TAYF_WORDMARK_WIDTH, size.height * .70f / TAYF_WORDMARK_HEIGHT)
                withTransform({
                    translate((size.width - TAYF_WORDMARK_WIDTH * factor) / 2f, (size.height - TAYF_WORDMARK_HEIGHT * factor) / 2f)
                    scale(factor, factor, pivot = Offset.Zero)
                }) {
                    // Refracted glass slices align into the full, correctly joined Arabic word.
                    val count = if (lite) 8 else (16 * settings.density).toInt().coerceIn(8, 24)
                    val glassAlpha = stage(t, .18f, .32f) * (1f - stage(t, .58f, .80f))
                    repeat(count) { i ->
                        val slice = TAYF_WORDMARK_WIDTH / count
                        val alignment = stage(t, .20f + i * .008f, .52f + i * .008f)
                        val displacement = (1f - alignment) * (if (i % 2 == 0) -180f else 180f)
                        val x = i * slice
                        if (glassAlpha > 0f) {
                            drawRect(Brush.verticalGradient(listOf(Color.Transparent, accent.copy(alpha = .12f), TayfCyan.copy(alpha = .08f))),
                                topLeft = Offset(x, -90f + displacement), size = androidx.compose.ui.geometry.Size(slice - 3f, TAYF_WORDMARK_HEIGHT + 180f))
                            clipRect(left = x, right = x + slice, top = -220f, bottom = TAYF_WORDMARK_HEIGHT + 220f) {
                                translate(top = displacement) {
                                    drawPath(word, Brush.linearGradient(listOf(accent, Color.White, TayfCyan),
                                        start = Offset.Zero, end = Offset(TAYF_WORDMARK_WIDTH, TAYF_WORDMARK_HEIGHT)), alpha = glassAlpha * alignment)
                                }
                            }
                        }
                    }
                    if (nameAlpha > 0f) {
                        if (!lite) repeat(4) { i ->
                            val depth = (4 - i) * (1f - settled)
                            translate(left = depth * 2f, top = depth * 3f) { drawPath(word, accent, alpha = nameAlpha * .13f) }
                        }
                        drawPath(word, Brush.linearGradient(listOf(lerp(accent, Color(0xFFF2F0FA), settled), Color.White,
                            lerp(TayfCyan, Color(0xFFD7D9E3), settled)),
                            start = Offset.Zero, end = Offset(TAYF_WORDMARK_WIDTH, TAYF_WORDMARK_HEIGHT)), alpha = nameAlpha)
                        if (settings.flowingLetters && t in 0.55f..0.86f) clipPath(word) {
                            val sweep = stage(t, .55f, .86f) * (TAYF_WORDMARK_WIDTH + 300f) - 150f
                            drawRect(Brush.horizontalGradient(listOf(Color.Transparent, Color.White.copy(alpha = .85f), Color.Transparent), sweep - 100f, sweep + 100f),
                                size = androidx.compose.ui.geometry.Size(TAYF_WORDMARK_WIDTH, TAYF_WORDMARK_HEIGHT))
                        }
                    }
                    if (settings.glow && !lite) repeat(8) { i ->
                        val alpha = stage(t, .22f, .42f) * (1f - stage(t, .60f, .88f)) * .45f
                        drawCircle(if (i % 2 == 0) accent else TayfCyan, radius = 2.5f,
                            center = Offset(i * 137f % TAYF_WORDMARK_WIDTH,
                                -70f + sin(t * PI * 2 * settings.speed + i).toFloat() * 30f + (i % 3) * (TAYF_WORDMARK_HEIGHT / 2)), alpha = alpha)
                    }
                }
            }
            Text("T A Y F", color = Color(0xFFD6D9E8).copy(alpha = stage(t, .68f, .88f)),
                fontSize = if (compact) 12.sp else 15.sp, letterSpacing = 3.sp, textAlign = TextAlign.Center)
            if (settings.showTagline) {
                Spacer(Modifier.height(if (compact) 10.dp else 18.dp))
                Text(lx("كل حكاية لها طيف", "Every story has a spectrum"),
                    color = Color(0xFFA9B0C7).copy(alpha = stage(t, .76f, .94f)),
                    style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
            }
        }
    }
}
