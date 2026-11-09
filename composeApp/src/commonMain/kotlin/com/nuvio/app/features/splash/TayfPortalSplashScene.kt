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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nuvio.app.core.ui.TayfOrbitalMark
import com.nuvio.app.features.luxo.lx

/** Uses the owner's actual vector emblem. One bounded animation; no background worker or endless particles. */
@Composable
internal fun TayfPortalSplashScene(settings: SplashSettings, replayKey: Int) {
    val time = remember(replayKey) { Animatable(0f) }
    LaunchedEffect(replayKey) { time.animateTo(5000f, tween(TAYF_INTRO_DURATION_MS, easing = LinearEasing)) }
    val purple = Color(0xFFB665FF)
    val cyan = Color(0xFF83F0DC)
    val ambient = rgbColor(settings.accentColor)
    BoxWithConstraints(Modifier.fillMaxSize().background(rgbColor(settings.backgroundColor)).safeDrawingPadding()) {
        val emblemSize = (minOf(maxWidth, maxHeight) * .42f * settings.logoScale).coerceIn(96.dp, 240.dp)
        Canvas(Modifier.fillMaxSize()) {
            val motion = tayfPortalMotion(time.value.toLong())
            if (settings.glow) drawCircle(Brush.radialGradient(listOf(ambient.copy(alpha = .12f * motion.emblem), Color.Transparent),
                center, size.minDimension * .58f), size.minDimension * .58f, center)
            val count = (10 * settings.density).toInt().coerceIn(5, 24)
            repeat(count) { i ->
                val x = size.width * ((i * 37 + 11) % 97) / 97f
                val y = size.height * ((i * 29 + 17) % 89) / 89f
                drawCircle(ambient.copy(alpha = .28f * motion.emblem), 1.dp.toPx(), Offset(x, y))
            }
            val y = size.height * .88f
            drawLine(purple.copy(alpha = .14f), Offset(size.width * .35f, y), Offset(size.width * .65f, y), 1.dp.toPx())
            drawLine(Brush.horizontalGradient(listOf(purple, cyan)), Offset(size.width * .35f, y),
                Offset(size.width * (.35f + .30f * (time.value / 5000f)), y), 1.dp.toPx())
        }
        Column(Modifier.align(Alignment.Center).padding(horizontal = 24.dp), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)) {
            TayfOrbitalMark(Modifier.size(emblemSize).graphicsLayer {
                val m = tayfPortalMotion(time.value.toLong())
                alpha = m.emblem; scaleX = .62f + .38f * m.emblem; scaleY = scaleX
            }, accent = purple, phase = tayfPortalMotion(time.value.toLong()).orbitDegrees * settings.speed, orbitColor = cyan)
            TayfBrandMark(Modifier.widthIn(max = 260.dp).fillMaxWidth(.65f).height(82.dp).graphicsLayer {
                val m = tayfPortalMotion(time.value.toLong()); alpha = m.word; translationY = (1f - m.word) * 20.dp.toPx()
            }, phase = if (settings.flowingLetters) time.value / 5000f else 0f, glow = settings.glow,
                accent = purple, reveal = tayfPortalMotion(time.value.toLong()).word)
            if (settings.showTagline) Text(lx("لكل حكاية، طيف.", "Every story has a spectrum."),
                modifier = Modifier.graphicsLayer { alpha = tayfPortalMotion(time.value.toLong()).caption },
                style = MaterialTheme.typography.bodyLarge, color = Color(0xFFCABFD9), fontWeight = FontWeight.Medium)
        }
    }
}
