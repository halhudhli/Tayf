package com.nuvio.app.features.luxo

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import java.io.ByteArrayOutputStream
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
actual fun rememberLuxoImagePicker(onPicked: (ByteArray, String) -> Unit): (() -> Unit)? {
    val context = LocalContext.current
    val callback = rememberUpdatedState(onPicked)
    val scope = rememberCoroutineScope()
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) scope.launch {
            val result = runCatching {
                withContext(Dispatchers.IO) {
                    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
                    check(bounds.outWidth > 0 && bounds.outHeight > 0)
                    var sample = 1
                    while (maxOf(bounds.outWidth, bounds.outHeight) / sample > 2048) sample *= 2
                    val options = BitmapFactory.Options().apply { inSampleSize = sample }
                    val bitmap = context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
                        ?: error("Invalid image")
                    var scaled: Bitmap? = null
                    try {
                        val factor = minOf(1f, 1280f / maxOf(bitmap.width, bitmap.height))
                        val image = if (factor < 1f) Bitmap.createScaledBitmap(bitmap,
                            (bitmap.width * factor).toInt().coerceAtLeast(1), (bitmap.height * factor).toInt().coerceAtLeast(1), true)
                            .also { scaled = it } else bitmap
                        ByteArrayOutputStream().use { output ->
                            check(image.compress(Bitmap.CompressFormat.JPEG, 85, output))
                            output.toByteArray()
                        }
                    } finally {
                        scaled?.takeIf { it !== bitmap }?.recycle()
                        bitmap.recycle()
                    }
                }
            }
            result.onSuccess { callback.value(it, "image/jpeg") }.onFailure {
                if (it is CancellationException) throw it
                Toast.makeText(context, "تعذّر قراءة الصورة. اختر صورة أخرى أو بحجم أصغر.", Toast.LENGTH_LONG).show()
            }
        }
    }
    return { runCatching { launcher.launch("image/*") } }
}
