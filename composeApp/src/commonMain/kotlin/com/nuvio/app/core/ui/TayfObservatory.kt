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
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

internal class TayfFacetShape(private val cut: Dp = 18.dp) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val c = with(density) { cut.toPx() }.coerceAtMost(size.minDimension * .18f)
        val p = Path().apply {
            if (layoutDirection == LayoutDirection.Rtl) {
                moveTo(0f, 0f); lineTo(size.width - c, 0f); lineTo(size.width, c)
                lineTo(size.width, size.height); lineTo(c, size.height); lineTo(0f, size.height - c)
            } else {
                moveTo(c, 0f); lineTo(size.width, 0f); lineTo(size.width, size.height - c)
                lineTo(size.width - c, size.height); lineTo(0f, size.height); lineTo(0f, c)
            }
            close()
        }
        return Outline.Generic(p)
    }
}

/** Opaque surfaces with a prism rim; never captures or blurs the screen behind a card. */
@Composable
internal fun Modifier.tayfPrism(
    shape: Shape = MaterialTheme.nuvio.shapes.card,
    accent: Color = MaterialTheme.nuvio.colors.accent,
): Modifier {
    val colors = MaterialTheme.nuvio.colors
    val fill = remember(colors.surface, accent) {
        Brush.linearGradient(listOf(lerp(colors.surface, accent, .035f), colors.surface))
    }
    return clip(shape).background(fill).drawBehind {
        val line = accent.copy(alpha = .46f)
        drawLine(line, Offset(0f, size.height), Offset(size.width * .28f, size.height), 1.dp.toPx())
        drawLine(line.copy(alpha = .22f), Offset(size.width, 0f), Offset(size.width, size.height * .30f), 1.dp.toPx())
    }
}

/** A cached illustration: no timers, particle systems, blur, network or image decoding. */
@Composable
internal fun Modifier.tayfObservatoryBackdrop(): Modifier {
    if (!LocalTayfInterface.current) return this
    val colors = MaterialTheme.nuvio.colors
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    return drawWithCache {
        val glow = Brush.radialGradient(listOf(colors.accent.copy(alpha = .075f), Color.Transparent),
            Offset(if (rtl) size.width else 0f, size.height * .32f), size.width.coerceAtLeast(1f))
        onDrawBehind {
            drawRect(colors.background); drawRect(glow)
            val x = if (rtl) size.width - 7.dp.toPx() else 7.dp.toPx()
            drawLine(colors.textPrimary.copy(alpha = .035f), Offset(x, 0f), Offset(x, size.height), .5.dp.toPx())
        }
    }
}

@Composable
internal fun TayfOrbitalMark(modifier: Modifier = Modifier, accent: Color = MaterialTheme.nuvio.colors.accent, phase: Float = 0f, orbitColor: Color = MaterialTheme.colorScheme.secondary) {
    val secondary = orbitColor
    Canvas(modifier) {
        val center = Offset(size.width / 2, size.height / 2)
        val radius = size.minDimension * .29f
        drawCircle(accent.copy(alpha = .09f), size.minDimension * .46f, center)
        drawCircle(accent.copy(alpha = .32f), radius, center, style = Stroke(1.dp.toPx()))
        rotate(phase, center) {
        drawArc(Brush.linearGradient(listOf(accent, secondary)), 215f, 245f, false,
            Offset(size.width * .08f, size.height * .29f), Size(size.width * .84f, size.height * .42f), style = Stroke(2.dp.toPx()))
        drawCircle(secondary, size.minDimension * .045f, Offset(size.width * .80f, size.height * .31f))
        }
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
    Column(modifier.fillMaxWidth().then(if (includeStatusBarPadding) Modifier.statusBarsPadding() else Modifier)
        .padding(top = 18.dp, bottom = 22.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            TayfOrbitalMark(Modifier.size(28.dp))
            Text(eyebrow ?: com.nuvio.app.features.luxo.lx("طيف / مساحتك", "TAYF / YOUR SPACE"),
                Modifier.weight(1f), color = colors.accent, style = MaterialTheme.typography.labelMedium,
                letterSpacing = androidx.compose.ui.unit.TextUnit.Unspecified)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), content = actions)
        }
        Text(title, style = MaterialTheme.typography.displayLarge, fontWeight = FontWeight.Black,
            color = colors.textPrimary)
        if (!subtitle.isNullOrBlank()) Text(subtitle, style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary, modifier = Modifier.widthIn(max = 560.dp))
        Box(Modifier.width(44.dp).height(3.dp).background(Brush.horizontalGradient(listOf(colors.accent, MaterialTheme.colorScheme.secondary))))
    }
}

@Composable
internal fun TayfSectionHeading(title: String, modifier: Modifier = Modifier, actions: @Composable RowScope.() -> Unit = {}) {
    val colors = MaterialTheme.nuvio.colors
    Row(modifier.fillMaxWidth().padding(top = 8.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(title, Modifier.weight(1f), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black,
            color = colors.textPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
        actions()
        Box(Modifier.width(20.dp).height(1.dp).background(colors.accent))
    }
}

@Composable
internal fun TayfMetric(value: String, label: String, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.nuvio.colors
    Column(modifier.padding(horizontal = 8.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(value, style = MaterialTheme.typography.headlineLarge, color = colors.textPrimary, fontWeight = FontWeight.Black)
        Text(label, style = MaterialTheme.typography.labelMedium, color = colors.textSecondary)
        Box(Modifier.fillMaxWidth().height(1.dp).background(colors.accent.copy(alpha = .24f)))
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
        RoundedCornerShape((radius / 3).coerceIn(3.dp, 10.dp))
        else RoundedCornerShape(radius)
}

@Composable
internal fun rememberTayfSurfaceStyle(): TayfSurfaceStyle {
    val enabled = LocalTayfInterface.current
    if (!enabled) return remember { TayfSurfaceStyle(false, null) }
    val colors = MaterialTheme.nuvio.colors
    return remember(enabled, colors) { TayfSurfaceStyle(enabled, colors) }
}
