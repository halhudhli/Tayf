package com.nuvio.app.core.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

/** Opaque surfaces with a prism rim; never captures or blurs the screen behind a card. */
@Composable
internal fun Modifier.tayfPrism(
    shape: Shape = MaterialTheme.nuvio.shapes.card,
    accent: Color = MaterialTheme.nuvio.colors.accent,
): Modifier {
    val colors = MaterialTheme.nuvio.colors
    val secondary = MaterialTheme.colorScheme.secondary
    val fill = remember(colors.surface, accent, secondary) {
        Brush.linearGradient(listOf(lerp(colors.surface, secondary, .08f), colors.surface, colors.surfaceElevated))
    }
    val rim = remember(colors.borderSubtle, accent, secondary) {
        Brush.linearGradient(listOf(accent.copy(alpha = .38f), colors.borderSubtle, colors.borderSubtle, secondary.copy(alpha = .24f)))
    }
    return clip(shape).background(fill).border(1.dp, rim, shape)
}

/** A cached illustration: no timers, particle systems, blur, network or image decoding. */
@Composable
internal fun Modifier.tayfObservatoryBackdrop(): Modifier {
    if (!LocalTayfInterface.current) return this
    val colors = MaterialTheme.nuvio.colors
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    return drawWithCache {
        val anchor = Offset(if (rtl) 0f else size.width, 0f)
        val light = Brush.radialGradient(listOf(colors.accent.copy(alpha = .10f), Color.Transparent), anchor, size.width.coerceAtLeast(1f))
        val line = colors.accent.copy(alpha = .07f)
        onDrawBehind {
            drawRect(colors.background)
            drawRect(light)
            val diameter = size.width * 1.12f
            drawArc(line, 10f, 155f, false, Offset(anchor.x - diameter / 2, -diameter * .60f), Size(diameter, diameter), style = Stroke(1.dp.toPx()))
            drawArc(line, 16f, 145f, false, Offset(anchor.x - diameter * .48f, -diameter * .54f), Size(diameter * .96f, diameter * .96f), style = Stroke(.5.dp.toPx()))
            for (i in 0 until 7) {
                val x = size.width * ((i * 37 + 19) % 97) / 97f
                val y = size.height * ((i * 23 + 11) % 63) / 100f
                drawCircle(colors.accent.copy(alpha = .13f), if (i % 3 == 0) 1.5.dp.toPx() else .7.dp.toPx(), Offset(x, y))
            }
        }
    }
}

@Composable
internal fun TayfOrbitalMark(modifier: Modifier = Modifier, accent: Color = MaterialTheme.nuvio.colors.accent) {
    val secondary = MaterialTheme.colorScheme.secondary
    Canvas(modifier) {
        val center = Offset(size.width / 2, size.height / 2)
        val radius = size.minDimension * .29f
        drawCircle(accent.copy(alpha = .09f), size.minDimension * .46f, center)
        drawCircle(accent.copy(alpha = .32f), radius, center, style = Stroke(1.dp.toPx()))
        drawArc(Brush.linearGradient(listOf(accent, secondary)), 215f, 245f, false,
            Offset(size.width * .08f, size.height * .29f), Size(size.width * .84f, size.height * .42f), style = Stroke(2.dp.toPx()))
        drawCircle(secondary, size.minDimension * .045f, Offset(size.width * .80f, size.height * .31f))
        drawCircle(accent, size.minDimension * .07f, center)
    }
}

@Composable
internal fun TayfPageIntro(
    title: String,
    modifier: Modifier = Modifier,
    eyebrow: String? = null,
    subtitle: String? = null,
    includeStatusBarPadding: Boolean = false,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val colors = MaterialTheme.nuvio.colors
    Row(modifier.fillMaxWidth().then(if (includeStatusBarPadding) Modifier.statusBarsPadding() else Modifier).tayfPrism().padding(18.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (!eyebrow.isNullOrBlank()) Text(eyebrow, style = MaterialTheme.typography.labelMedium,
                color = colors.accent, fontWeight = FontWeight.SemiBold)
            Text(title, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold, color = colors.textPrimary)
            if (!subtitle.isNullOrBlank()) Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), content = actions)
        }
        TayfOrbitalMark(Modifier.size(56.dp))
    }
}

@Composable
internal fun TayfSectionHeading(title: String, modifier: Modifier = Modifier, actions: @Composable RowScope.() -> Unit = {}) {
    val colors = MaterialTheme.nuvio.colors
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(Modifier.width(3.dp).height(24.dp).clip(RoundedCornerShape(4.dp)).background(Brush.verticalGradient(listOf(colors.accent, MaterialTheme.colorScheme.secondary))))
        Text(title, Modifier.weight(1f), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold,
            color = colors.textPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
        actions()
    }
}

@Composable
internal fun TayfMetric(value: String, label: String, modifier: Modifier = Modifier) {
    Column(modifier.tayfPrism(RoundedCornerShape(18.dp)).padding(horizontal = 16.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(value, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.nuvio.colors.textPrimary, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.nuvio.colors.textSecondary)
    }
}

/** A captured palette can be used from Canvas/DrawScope without composition reads per frame. */
@androidx.compose.runtime.Immutable
internal data class TayfSurfaceStyle(
    private val active: Boolean,
    private val colors: NuvioColorTokens?,
) {
    fun ink(original: Color): Color = if (active && colors != null) colors.textPrimary.copy(alpha = original.alpha) else original
    fun surface(original: Color): Color = if (active && colors != null) colors.surface.copy(alpha = original.alpha) else original
    fun background(original: Color): Color = if (active && colors != null) colors.background.copy(alpha = original.alpha) else original
    fun shape(radius: androidx.compose.ui.unit.Dp): RoundedCornerShape = if (active)
        RoundedCornerShape(topStart = radius + 5.dp, topEnd = (radius / 2).coerceAtLeast(5.dp),
            bottomEnd = radius + 5.dp, bottomStart = (radius / 2).coerceAtLeast(5.dp))
        else RoundedCornerShape(radius)
}

@Composable
internal fun rememberTayfSurfaceStyle(): TayfSurfaceStyle {
    val enabled = LocalTayfInterface.current
    if (!enabled) return remember { TayfSurfaceStyle(false, null) }
    val colors = MaterialTheme.nuvio.colors
    return remember(enabled, colors) { TayfSurfaceStyle(enabled, colors) }
}
