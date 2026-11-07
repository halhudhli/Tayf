package com.nuvio.app.features.details.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import com.nuvio.app.core.ui.tayfPrism
import com.nuvio.app.core.ui.LocalTayfInterface
import com.nuvio.app.core.ui.nuvio
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun DetailSection(
    title: String,
    modifier: Modifier = Modifier,
    showHeader: Boolean = true,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = modifier.fillMaxWidth().then(
            if (LocalTayfInterface.current) Modifier
                .tayfPrism()
                .padding(22.dp) else Modifier,
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        if (showHeader) {
            DetailSectionTitle(title = title)
        }
        content()
    }
}

@Composable
fun DetailSectionTitle(
    title: String,
    fullWidth: Boolean = true,
    modifier: Modifier = Modifier,
) {
    if (LocalTayfInterface.current && fullWidth) {
        com.nuvio.app.core.ui.TayfSectionHeading(title, modifier)
        return
    }

    val titleModifier = if (fullWidth) modifier.fillMaxWidth() else modifier
    BoxWithConstraints(modifier = titleModifier) {
        val titleSize = if (maxWidth >= 720.dp) 22.sp else 20.sp
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge.copy(
                fontSize = titleSize,
                fontWeight = FontWeight.SemiBold,
            ),
            color = MaterialTheme.colorScheme.onBackground,
        )
    }
}