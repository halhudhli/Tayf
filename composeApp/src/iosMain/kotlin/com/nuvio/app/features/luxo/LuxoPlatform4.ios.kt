package com.nuvio.app.features.luxo

import androidx.compose.runtime.Composable

@Composable
actual fun rememberLuxoImagePicker(onPicked: (ByteArray, String) -> Unit): (() -> Unit)? = null
