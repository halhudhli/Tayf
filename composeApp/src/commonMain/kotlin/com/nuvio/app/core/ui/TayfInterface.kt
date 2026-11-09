package com.nuvio.app.core.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import com.nuvio.app.navigation.PlayerRoute

/** Scoped to browsing entries. A PlayerRoute always receives its original theme and controls. */
internal val LocalTayfInterface = staticCompositionLocalOf { false }

internal fun tayfInterfaceEntry(key: NavKey, entry: NavEntry<NavKey>): NavEntry<NavKey> =
    if (key is PlayerRoute) entry else NavEntry(key = key, contentKey = entry.contentKey, metadata = entry.metadata) {
        TayfInterface(tone = when (key) {
            is com.nuvio.app.navigation.PersonDetailRoute -> Color(0xFFE3BF83)
            is com.nuvio.app.navigation.DetailRoute -> Color(0xFFB9A2F5)
            is com.nuvio.app.navigation.EntityBrowseRoute -> Color(0xFF83D9D0)
            is com.nuvio.app.navigation.DownloadsRoute, is com.nuvio.app.navigation.DownloadShowRoute -> Color(0xFF9CCFB1)
            else -> null
        }) { entry.Content() }
    }

@Composable
internal fun TayfInterface(modifier: Modifier = Modifier, tone: Color? = null, content: @Composable () -> Unit) {
    if (LocalTayfInterface.current) {
        Box(modifier) { content() }
        return
    }
    BoxWithConstraints(modifier = modifier) {
        val layout = tayfObservatoryLayout(maxWidth.value, LocalDensity.current.fontScale)
        val base = MaterialTheme.nuvio
        val type = MaterialTheme.typography
        val scheme = MaterialTheme.colorScheme
        val dark = base.colors.background.luminance() < .40f
        val tokens = remember(base, layout, dark) {
            val ink = if (dark) lerp(base.colors.background, Color(0xFF08070D), .60f)
                else lerp(base.colors.background, Color(0xFFF7F3F9), .55f)
            val panel = if (dark) lerp(ink, Color(0xFF292037), .38f) else Color(0xFFFFFCFF)
            val text = if (dark) Color(0xFFF2F6F8) else Color(0xFF251D31)
            val accent = base.colors.accent
            base.copy(
                colors = base.colors.copy(background = ink, surface = panel,
                    surfaceCard = panel, surfaceElevated = lerp(panel, accent, .055f),
                    surfaceSheet = panel, surfaceDialog = panel, surfacePopover = panel, nativeChrome = ink,
                    textPrimary = text, textSecondary = if (dark) Color(0xFFB6C7D1) else Color(0xFF475D68),
                    textMuted = if (dark) Color(0xFF91A9B7) else Color(0xFF5C707A),
                    borderSubtle = text.copy(alpha = if (dark) .09f else .12f),
                    borderDefault = accent.copy(alpha = .25f), borderSelected = accent.copy(alpha = .64f)),
                spacing = base.spacing.copy(screenHorizontal = layout.horizontalInset.dp, screenTop = 18.dp,
                    listGap = 20.dp, sectionGap = 38.dp, cardPadding = 18.dp, controlGap = 12.dp),
                shapes = base.shapes.copy(
                    card = TayfFacetShape(20.dp),
                    compactCard = RoundedCornerShape(7.dp),
                    sheet = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                    dialog = TayfFacetShape(22.dp), button = RoundedCornerShape(7.dp),
                    chip = RoundedCornerShape(5.dp), poster = RoundedCornerShape(3.dp)),
            )
        }
        val colors = tokens.colors
        CompositionLocalProvider(LocalTayfInterface provides true, LocalNuvioThemeTokens provides tokens) {
            MaterialTheme(
                colorScheme = scheme.copy(background = colors.background, onBackground = colors.textPrimary,
                    surface = colors.surface, onSurface = colors.textPrimary, onSurfaceVariant = colors.textSecondary,
                    surfaceContainer = colors.surface, surfaceContainerHigh = colors.surfaceElevated,
                    surfaceContainerHighest = colors.surfaceElevated, surfaceContainerLow = colors.surface,
                    surfaceContainerLowest = colors.background, outline = colors.borderDefault,
                    outlineVariant = colors.borderSubtle, primary = colors.accent, onPrimary = colors.onAccent,
                    primaryContainer = lerp(colors.surface, colors.accent, .14f), onPrimaryContainer = colors.textPrimary,
                    secondary = if (dark) tone ?: Color(0xFF8EDDD0) else if (tone != null) lerp(tone, Color(0xFF183E47), .58f) else Color(0xFF226E69),
                    secondaryContainer = lerp(colors.surface, Color(0xFF43A99C), .14f), onSecondaryContainer = colors.textPrimary),
                shapes = MaterialTheme.shapes.copy(small = RoundedCornerShape(12.dp), medium = RoundedCornerShape(18.dp),
                    large = RoundedCornerShape(26.dp), extraLarge = RoundedCornerShape(32.dp)),
                typography = type.copy(displayLarge = type.displayLarge.copy(fontSize = if (layout.useTwoPanes) 54.sp else 38.sp,
                    lineHeight = if (layout.useTwoPanes) 66.sp else 50.sp),
                    headlineLarge = type.headlineLarge.copy(fontSize = if (layout.useTwoPanes) 32.sp else 27.sp, lineHeight = if (layout.useTwoPanes) 44.sp else 38.sp),
                    titleLarge = type.titleLarge.copy(fontSize = 22.sp, lineHeight = 32.sp),
                    bodyLarge = type.bodyLarge.copy(lineHeight = 26.sp)),
                content = content,
            )
        }
    }
}
