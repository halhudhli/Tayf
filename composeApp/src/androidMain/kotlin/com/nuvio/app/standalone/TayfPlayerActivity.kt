package com.nuvio.app.standalone

import android.content.Intent
import android.content.res.Configuration
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.zIndex
import androidx.compose.ui.unit.dp
import com.nuvio.app.AppEnvironment
import com.nuvio.app.core.ui.*
import com.nuvio.app.core.ui.glass.rememberNuvioBackdrop
import com.nuvio.app.features.luxo.lx
import com.nuvio.app.features.player.PlayerPictureInPictureManager
import com.nuvio.app.features.player.PlayerScreen
import com.nuvio.app.features.streams.StreamSubtitle
import com.nuvio.app.features.watchprogress.WatchProgressRepository
import java.security.MessageDigest

private data class MediaInput(val id: Long, val uri: String, val title: String, val position: Long,
    val headers: Map<String, String>, val subtitles: List<StreamSubtitle>, val videoId: String)

private object PlayerEntrySession { var current: MediaInput? = null; var external = false }

/** Separate app entry point. The existing player implementation is used without changing its files. */
class TayfPlayerActivity : AppCompatActivity() {
    private var media by mutableStateOf<MediaInput?>(null)
    private var error by mutableStateOf<String?>(null)
    private var sequence = 0L
    private var externalLaunch = false

    override fun onCreate(savedInstanceState: Bundle?) {
        initializeStandalonePlayerStorage(applicationContext)
        super.onCreate(savedInstanceState)
        val previous = PlayerEntrySession.current
        if (previous != null && (savedInstanceState != null || intent?.action == Intent.ACTION_MAIN)) {
            media = previous; sequence = previous.id; externalLaunch = PlayerEntrySession.external
        } else acceptIntent(intent)
        setContent {
            AppEnvironment {
                var showLicenses by remember { mutableStateOf(false) }
                BackHandler(enabled = showLicenses) { showLicenses = false }
                val source = rememberNuvioBackdrop()
                val sheets = remember(source) { NuvioSheetBackdrop(source) }
                Box(Modifier.fillMaxSize()) {
                NuvioSheetBackdropHost(sheets) {
                    val current = media
                    if (current == null) {
                        TayfInterface(Modifier.fillMaxSize()) {
                            if (showLicenses) com.nuvio.app.features.settings.LicensesAttributionsSettingsScreen(onBack = { showLicenses = false })
                            else PlayerStart(error = error, onLicenses = { showLicenses = true }, onOpen = { raw -> openSource(raw, null, emptyMap(), emptyList(), 0) },
                                onFile = { uri ->
                                    runCatching { contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
                                    val name = runCatching {
                                        contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                                            if (c.moveToFirst()) c.getString(0) else null
                                        }
                                    }.getOrNull()
                                    openSource(uri.toString(), name, emptyMap(), emptyList(), 0)
                                })
                        }
                    } else key(current.id) {
                        // The browsing theme is intentionally absent here, just like Tayf's PlayerRoute.
                        PlayerScreen(profileId = 1, title = current.title, sourceUrl = current.uri,
                            sourceHeaders = current.headers, externalSubtitles = current.subtitles,
                            providerName = "Tayf Player", streamTitle = current.title, streamSubtitle = null,
                            parentMetaId = current.videoId, parentMetaType = "external", videoId = current.videoId,
                            initialPositionMs = current.position, onBack = ::finishPlayback,
                            modifier = Modifier.fillMaxSize())
                    }
                }
                NuvioToastHost(Modifier.align(Alignment.TopCenter).zIndex(20f))
                }
            }
        }
    }

    private fun playerText(ar: String, en: String): String =
        if (resources.configuration.locales[0].language == "ar") ar else en

    private fun acceptIntent(input: Intent?) {
        if (input == null || input.action !in setOf(Intent.ACTION_VIEW, Intent.ACTION_SEND)) return
        externalLaunch = true
        runCatching { decodeExternalIntent(input) }.onFailure {
            media = null; PlayerEntrySession.current = null
            error = playerText("تعذّر قراءة طلب الفيديو. اختر الملف أو أدخل رابطه من جديد.", "Could not read the video request. Choose the file or enter its URL again.")
        }
    }

    @Suppress("DEPRECATION")
    private fun decodeExternalIntent(input: Intent) {
        val uri = input.dataString ?: (input.getParcelableExtra<Uri>(Intent.EXTRA_STREAM))?.toString()
            ?: input.getStringExtra(Intent.EXTRA_TEXT)
        val headers = (input.getStringArrayExtra("headers") ?: input.getStringArrayExtra("http-header-fields"))?.toList().orEmpty()
        val subtitles = input.getParcelableArrayExtra("subs").orEmpty().filterIsInstance<Uri>()
            .take(32).mapNotNull { u -> externalMediaSource(u.toString())?.let { StreamSubtitle(it, "und") } }
        val position = (input.extras?.get("position") as? Number)?.toLong()
            ?: (input.extras?.get("startfrom") as? Number)?.toLong() ?: 0L
        openSource(uri, input.getStringExtra(Intent.EXTRA_TITLE) ?: input.getStringExtra("title"),
            externalMediaHeaders(headers), subtitles, position)
    }

    private fun openSource(raw: String?, title: String?, headers: Map<String, String>, subtitles: List<StreamSubtitle>, position: Long) {
        val clean = externalMediaSource(raw)
        if (clean == null || runCatching { Uri.parse(clean).authority.isNullOrBlank() }.getOrDefault(true)) {
            error = playerText("اختر ملف فيديو أو أدخل رابط HTTP/HTTPS صالحًا.", "Choose a video or enter a valid HTTP/HTTPS URL.")
            media = null; PlayerEntrySession.current = null
            return
        }
        val id = "external:" + MessageDigest.getInstance("SHA-256").digest(clean.toByteArray()).joinToString("") { "%02x".format(it) }
        error = null
        media = MediaInput(++sequence, clean, title?.take(512)?.takeIf { it.isNotBlank() } ?: playerText("فيديو", "Video"),
            externalMediaPosition(position), headers, subtitles, id)
        PlayerEntrySession.current = media; PlayerEntrySession.external = externalLaunch
    }

    private fun finishPlayback() {
        val old = media
        if (externalLaunch) {
            val result = Intent()
            val progress = WatchProgressRepository.uiState.value.entries.firstOrNull { it.videoId == old?.videoId }
            // Return only actual recorded progress, never fabricate a live playback position.
            if (progress != null) {
                result.putExtra("position", progress.lastPositionMs.coerceAtMost(Int.MAX_VALUE.toLong()).toInt())
                result.putExtra("duration", progress.durationMs.coerceAtMost(Int.MAX_VALUE.toLong()).toInt())
            }
            setResult(RESULT_OK, result); PlayerEntrySession.current = null; finish()
        } else { media = null; PlayerEntrySession.current = null }
    }

    override fun onNewIntent(intent: Intent) { super.onNewIntent(intent); setIntent(intent); acceptIntent(intent) }
    override fun onUserLeaveHint() { super.onUserLeaveHint(); PlayerPictureInPictureManager.onUserLeaveHint(this) }
    override fun onPictureInPictureModeChanged(inPip: Boolean, config: Configuration) {
        super.onPictureInPictureModeChanged(inPip, config)
        PlayerPictureInPictureManager.onPictureInPictureModeChanged(this, inPip)
    }
}

@Composable
private fun PlayerStart(error: String?, onLicenses: () -> Unit, onOpen: (String) -> Unit, onFile: (Uri) -> Unit) {
    var url by remember { mutableStateOf("") }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { it?.let(onFile) }
    NuvioScreen {
        item { TayfPageIntro(lx("مشغّل طيف", "Tayf Player"), eyebrow = lx("مشغّلك، مستقلًا", "YOUR PLAYER, INDEPENDENT"),
            subtitle = lx("افتح فيديو من جهازك أو رابطًا مباشرًا. لا يلزم تسجيل الدخول.", "Open a local video or direct stream. No sign-in required.")) }
        item {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(18.dp)) {
                TayfOrbitalMark(Modifier.align(Alignment.CenterHorizontally).size(112.dp))
                NuvioInputField(value = url, onValueChange = { url = it }, placeholder = "https://…", modifier = Modifier.fillMaxWidth())
                Button(onClick = { onOpen(url) }, enabled = url.isNotBlank(), modifier = Modifier.fillMaxWidth()) { Text(lx("تشغيل الرابط", "Play URL")) }
                OutlinedButton(onClick = { picker.launch(arrayOf("video/*", "application/vnd.apple.mpegurl", "application/x-mpegurl")) },
                    modifier = Modifier.fillMaxWidth()) { Text(lx("اختيار ملف فيديو", "Choose video file")) }
                TextButton(onClick = onLicenses) { Text(lx("التراخيص والشكر", "Licenses and credits")) }
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                Text(lx("يظهر مشغّل طيف أيضًا في قائمة «فتح باستخدام» من طيف والتطبيقات الأخرى.",
                    "Tayf Player also appears in Open with from Tayf and other apps."), style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
