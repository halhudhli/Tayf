package com.nuvio.app.features.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nuvio.app.features.luxo.lx
import com.nuvio.app.features.splash.TayfBrandMark

/** Shared identity for authentication, settings and other existing wordmark hosts. */
@Composable
internal fun AppBrandWordmark(
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    icon: AppIconOption? = null,
) {
    val state by remember {
        AppIconRepository.ensureLoaded()
        AppIconRepository.state
    }.collectAsStateWithLifecycle()
    Row(
        modifier = modifier.semantics {
            if (contentDescription != null) this.contentDescription = contentDescription
        },
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TayfBrandMark(Modifier.size(32.dp), accent = (icon ?: state.selected).tayfAccent)
        Text(lx("طيف", "Tayf"), color = Color.White, fontSize = 28.sp,
            fontWeight = FontWeight.Bold, maxLines = 1)
    }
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
