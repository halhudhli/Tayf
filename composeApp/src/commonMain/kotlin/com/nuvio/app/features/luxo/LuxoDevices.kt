package com.nuvio.app.features.luxo

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.nuvio.app.core.deeplink.buildMetaDeepLinkUrl
import com.nuvio.app.features.details.LuxoCompanionApi
import com.nuvio.app.features.watchprogress.WatchProgressRepository
import kotlinx.coroutines.delay
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.longOrNull
import kotlinx.serialization.json.put

// ---------------------------------------------------------------- platform hooks

/** Google TV «أكمل المشاهدة» row (Watch Next). Entries: id, title, subtitle, poster, deep link, positionMs, durationMs, isEpisode, lastMs. */
data class LuxoWatchNextEntry(
    val id: String, val title: String, val subtitle: String?, val poster: String?, val deepLink: String,
    val positionMs: Long, val durationMs: Long, val isEpisode: Boolean, val lastMs: Long,
)

expect fun luxoPublishWatchNext(entries: List<LuxoWatchNextEntry>)

// ---------------------------------------------------------------- hosts

/** Keeps the widget's next-episode line and the Google TV row up to date. */
@Composable
fun LuxoDeviceSync() {
    val f = rememberLuxoFeatures()
    // Google TV Watch Next.
    if (luxoIsTv()) {
        val progress by remember { WatchProgressRepository.ensureLoaded(); WatchProgressRepository.uiState }.collectAsState()
        LaunchedEffect(f.googleTvRow, progress.entries) {
            if (!f.googleTvRow) { runCatching { luxoPublishWatchNext(emptyList()) }; return@LaunchedEffect }
            delay(4_000L)
            val entries = progress.entries.filter { !it.isCompleted && it.durationMs > 0 && it.parentMetaId !in progress.hiddenContentIds }
                .groupBy { it.parentMetaId }.mapNotNull { (_, es) -> es.maxByOrNull { it.lastUpdatedEpochMs } }
                .sortedByDescending { it.lastUpdatedEpochMs }.take(8)
                .map { e ->
                    LuxoWatchNextEntry(
                        id = e.parentMetaId, title = e.title,
                        subtitle = if (e.seasonNumber != null) "الموسم ${e.seasonNumber} · الحلقة ${e.episodeNumber}" else null,
                        poster = e.background ?: e.poster,
                        deepLink = buildMetaDeepLinkUrl(if (e.parentMetaType == "movie") "movie" else "series", e.parentMetaId),
                        positionMs = e.lastPositionMs, durationMs = e.durationMs, isEpisode = e.seasonNumber != null, lastMs = e.lastUpdatedEpochMs,
                    )
                }
            runCatching { luxoPublishWatchNext(entries) }
        }
    }
    // Widget: nearest upcoming episode.
    if (!luxoIsTv()) {
        val upcoming by remember { com.nuvio.app.features.library.libraryUpcomingEpisodesFlow(days = 30) }.collectAsState(initial = emptyList())
        LaunchedEffect(f.widgetNext, upcoming) {
            if (!f.widgetNext) { luxoPublishWidgetNext(null); return@LaunchedEffect }
            val today = kotlin.time.Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
            val next = upcoming.mapNotNull { u -> runCatching { LocalDate.parse(u.dateIso.take(10)) }.getOrNull()?.let { u to it } }
                .filter { it.second >= today }.minByOrNull { it.second }
            val line = next?.let { (u, d) ->
                val days = (d.toEpochDays() - today.toEpochDays()).toLong()
                val whenText = when (days) { 0L -> "اليوم"; 1L -> "غداً"; 2L -> "بعد يومين"; in 3L..10L -> "بعد $days أيام"; else -> "بعد $days يوماً" }
                "⏳ ${u.item.name}" + (u.episodeNumber?.let { " · الحلقة $it" } ?: "") + " — $whenText"
            }
            luxoPublishWidgetNext(line)
        }
    }
}
