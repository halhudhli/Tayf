package com.nuvio.app.features.settings

import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.nuvio.app.features.splash.TayfBrandMark
import com.nuvio.app.features.splash.TAYF_WORDMARK_WIDTH
import com.nuvio.app.features.splash.TAYF_WORDMARK_HEIGHT

/** One complete wordmark across authentication, settings, footers and other brand hosts. */
@Composable
internal fun AppBrandWordmark(modifier: Modifier = Modifier, contentDescription: String? = null, icon: AppIconOption? = null) {
    val state by remember { AppIconRepository.ensureLoaded(); AppIconRepository.state }.collectAsStateWithLifecycle()
    TayfBrandMark(modifier.height(36.dp).aspectRatio(TAYF_WORDMARK_WIDTH / TAYF_WORDMARK_HEIGHT)
        .semantics { this.contentDescription = contentDescription ?: "طيف — Tayf" },
        accent = (icon ?: state.selected).tayfAccent)
}

internal val AppIconOption.tayfAccent: Color
    get() = when (this) {
        AppIconOption.ORIGINAL -> Color(0xFFA78BFA)
        AppIconOption.ARCTIC_BLUE -> Color(0xFF67E8F9)
        AppIconOption.COPPER -> Color(0xFFD99A6C)
        AppIconOption.EMERALD -> Color(0xFF55D6A0)
        AppIconOption.GRAPHITE -> Color(0xFFCBD5E1)
        AppIconOption.ROSE_GOLD -> Color(0xFFF0ACC6)
    }
