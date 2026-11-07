package com.nuvio.app.core.ui

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import com.nuvio.app.navigation.PlayerRoute

/** The new browsing system is scoped per entry. Playback never inherits these overrides. */
internal val LocalTayfInterface = staticCompositionLocalOf { false }

internal fun tayfInterfaceEntry(key: NavKey, entry: NavEntry<NavKey>): NavEntry<NavKey> =
    if (key is PlayerRoute) entry else NavEntry(key = key, contentKey = entry.contentKey, metadata = entry.metadata) {
        TayfInterface { entry.Content() }
    }

@Composable
internal fun TayfInterface(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    BoxWithConstraints(modifier = modifier) {
        val wide = maxWidth >= 840.dp
        val base = MaterialTheme.nuvio
        val typography = MaterialTheme.typography
        val tokens = remember(base, wide) {
            base.copy(
                spacing = base.spacing.copy(
                    screenHorizontal = if (wide) 32.dp else 20.dp,
                    screenTop = 20.dp,
                    listGap = 14.dp,
                    sectionGap = 28.dp,
                    cardPadding = if (wide) 24.dp else 20.dp,
                    controlGap = 12.dp,
                ),
                shapes = base.shapes.copy(
                    card = RoundedCornerShape(20.dp),
                    compactCard = RoundedCornerShape(14.dp),
                    sheet = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                    dialog = RoundedCornerShape(24.dp),
                    button = RoundedCornerShape(14.dp),
                    chip = RoundedCornerShape(12.dp),
                    poster = RoundedCornerShape(14.dp),
                ),
            )
        }
        CompositionLocalProvider(LocalTayfInterface provides true, LocalNuvioThemeTokens provides tokens) {
            MaterialTheme(
                colorScheme = MaterialTheme.colorScheme,
                shapes = MaterialTheme.shapes.copy(
                    small = RoundedCornerShape(10.dp),
                    medium = RoundedCornerShape(14.dp),
                    large = RoundedCornerShape(20.dp),
                    extraLarge = RoundedCornerShape(28.dp),
                ),
                typography = typography.copy(
                    displayLarge = typography.displayLarge.copy(fontSize = if (wide) 34.sp else 28.sp, lineHeight = if (wide) 44.sp else 38.sp),
                    headlineLarge = typography.headlineLarge.copy(fontSize = if (wide) 30.sp else 26.sp, lineHeight = if (wide) 40.sp else 36.sp),
                ),
                content = content,
            )
        }
    }
}
