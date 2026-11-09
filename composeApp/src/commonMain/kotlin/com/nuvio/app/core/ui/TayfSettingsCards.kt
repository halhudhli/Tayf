package com.nuvio.app.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/** Settings have their own familiar card treatment; the rest of Portal stays intact. */
@Composable
internal fun Modifier.tayfSettingsCard(accent: Color = MaterialTheme.nuvio.colors.accent): Modifier {
    val colors = MaterialTheme.nuvio.colors
    val shape = RoundedCornerShape(22.dp)
    return clip(shape).background(colors.surfaceElevated)
        .border(1.dp, Brush.linearGradient(listOf(accent.copy(alpha = .36f), colors.borderSubtle, accent.copy(alpha = .12f))), shape)
}
