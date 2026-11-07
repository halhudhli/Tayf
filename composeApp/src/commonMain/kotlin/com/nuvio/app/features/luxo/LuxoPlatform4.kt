package com.nuvio.app.features.luxo

import androidx.compose.runtime.Composable

/** A starter that opens the photo picker; the picked image comes back as (bytes, mime type). */
@Composable
expect fun rememberLuxoImagePicker(onPicked: (ByteArray, String) -> Unit): (() -> Unit)?
