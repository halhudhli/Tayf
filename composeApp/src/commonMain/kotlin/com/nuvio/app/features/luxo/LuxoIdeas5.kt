package com.nuvio.app.features.luxo

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil3.compose.AsyncImage
import com.nuvio.app.features.luxo.LuxoTmdbLite.a
import com.nuvio.app.features.luxo.LuxoTmdbLite.d
import com.nuvio.app.features.luxo.LuxoTmdbLite.i
import com.nuvio.app.features.luxo.LuxoTmdbLite.s
import com.nuvio.app.features.watchprogress.WatchProgressEntry
import com.nuvio.app.features.watchprogress.WatchProgressRepository
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

// ================================================================ «خريطة تقييم الحلقات»

private data class EpCell(val season: Int, val episode: Int, val name: String, val rating: Double?)

private fun ratingColor(r: Double?): Color = when {
    r == null || r <= 0.0 -> Color.White.copy(alpha = 0.08f)
    r >= 9.0 -> Color(0xFF1B7F4B)
    r >= 8.0 -> Color(0xFF2FA86A)
    r >= 7.0 -> Color(0xFFC9A227)
    r >= 6.0 -> Color(0xFFD9772B)
    else -> Color(0xFFC0392B)
}

/** A chip on series pages that opens a grid of every episode coloured by its rating. */
@Composable
fun LuxoEpisodeMapChip(title: String, tmdbId: String?, mediaType: String?) {
    if (!rememberLuxoFeatures().episodeMap || tmdbId == null || mediaType != "tv") return
    var open by remember { mutableStateOf(false) }
    IChip("🟩 خريطة تقييم الحلقات") { open = true }
    if (open) LuxoEpisodeMapDialog(title, tmdbId) { open = false }
}

@Composable
private fun LuxoEpisodeMapDialog(title: String, tmdbId: String, onDismiss: () -> Unit) {
    val observatory = com.nuvio.app.core.ui.rememberTayfSurfaceStyle()
    var seasons by remember { mutableStateOf<List<List<EpCell>>?>(null) }
    var picked by remember { mutableStateOf<EpCell?>(null) }
    LaunchedEffect(tmdbId) {
        val show = LuxoTmdbLite.get("tv/$tmdbId", mapOf("language" to "ar"))
        val numbers = show?.a("seasons").orEmpty().mapNotNull { it.i("season_number") }.filter { it > 0 }.sorted().take(40)
        seasons = numbers.mapNotNull { n ->
            val season = LuxoTmdbLite.get("tv/$tmdbId/season/$n", mapOf("language" to "ar")) ?: return@mapNotNull null
            season.a("episodes").mapNotNull { e ->
                val ep = e.i("episode_number") ?: return@mapNotNull null
                val votes = e.i("vote_count") ?: 0
                EpCell(n, ep, e.s("name").orEmpty(), e.d("vote_average")?.takeIf { votes > 0 })
            }.takeIf { it.isNotEmpty() }
        }
    }
    IDialog("🟩 خريطة تقييم الحلقات", onDismiss) {
        Text(title, color = observatory.ink(Color.White).copy(alpha = 0.6f), fontSize = 13.sp)
        val data = seasons
        when {
            data == null -> Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            data.isEmpty() -> Text("لا تتوفر تقييمات الحلقات لهذا العمل", color = observatory.ink(Color.White).copy(alpha = 0.7f))
            else -> {
                val all = data.flatten().mapNotNull { it.rating }
                if (all.isNotEmpty()) {
                    val best = data.flatten().filter { it.rating != null }.maxBy { it.rating!! }
                    Text(
                        "متوسط الحلقات ${fmt1(all.average())} · الأعلى: م${best.season} ح${best.episode} (${fmt1(best.rating!!)})",
                        color = observatory.ink(Color.White).copy(alpha = 0.75f), fontSize = 12.sp,
                    )
                }
                Column(
                    Modifier.heightIn(max = 460.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    data.forEach { season ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("م${season.first().season}", color = observatory.ink(Color.White).copy(alpha = 0.6f), fontSize = 12.sp, modifier = Modifier.width(34.dp))
                            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                season.forEach { cell ->
                                    Box(
                                        Modifier.size(34.dp).clip(observatory.shape(7.dp)).background(ratingColor(cell.rating))
                                            .then(if (picked == cell) Modifier.border(2.dp, observatory.ink(Color.White), observatory.shape(7.dp)) else Modifier)
                                            .clickable { picked = cell },
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(cell.rating?.let { fmt1(it) } ?: "–", color = observatory.ink(Color.White), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
                picked?.let { c ->
                    Text(
                        "الموسم ${c.season} · الحلقة ${c.episode}" + (if (c.name.isNotBlank()) " — ${c.name}" else "") + (c.rating?.let { " · ★ ${fmt1(it)}" } ?: ""),
                        color = observatory.ink(Color.White), fontSize = 13.sp,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    listOf("9+" to 9.5, "8" to 8.5, "7" to 7.5, "6" to 6.5, "أقل" to 5.0).forEach { (label, v) ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(12.dp).clip(observatory.shape(3.dp)).background(ratingColor(v)))
                            Text(" $label", color = observatory.ink(Color.White).copy(alpha = 0.6f), fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}

private fun fmt1(v: Double): String {
    val t = kotlin.math.round(v * 10).toInt()
    return "${t / 10}.${t % 10}"
}

// ================================================================ «ما بدأته ولم يكتمل»

object LuxoUnfinished {
    private fun key() = "unfinished_hidden_${com.nuvio.app.features.profiles.ProfileRepository.activeProfileId}"
    var version by mutableStateOf(0)
        private set

    fun hidden(): Set<String> { version; return LuxoPrefsStorage.load(key()).orEmpty().split('\n').filter { it.isNotBlank() }.toSet() }
    fun hide(id: String) { LuxoPrefsStorage.save(key(), (hidden() + id).joinToString("\n")); version++ }

    const val STALE_DAYS = 21
}

@Composable
fun LuxoUnfinishedDialog(onDismiss: () -> Unit) {
    val observatory = com.nuvio.app.core.ui.rememberTayfSurfaceStyle()
    val state by remember { WatchProgressRepository.ensureLoaded(); WatchProgressRepository.uiState }.collectAsState()
    val hidden = LuxoUnfinished.hidden()
    val now = luxoNowMs()
    val list: List<WatchProgressEntry> = remember(state.entries, hidden) {
        state.entries
            .filter { !it.isCompleted && it.parentMetaId !in hidden && it.parentMetaId !in state.hiddenContentIds }
            .groupBy { it.parentMetaId }
            .mapNotNull { (_, es) -> es.maxByOrNull { it.lastUpdatedEpochMs } }
            .filter { now - it.lastUpdatedEpochMs > LuxoUnfinished.STALE_DAYS * 86_400_000L }
            .sortedByDescending { it.lastUpdatedEpochMs }
    }
    IDialog("⏸️ ما بدأته ولم يكتمل", onDismiss) {
        Text("أعمال لم تُفتح منذ أكثر من ثلاثة أسابيع. يمكن إكمالها أو إخفاؤها من هذه القائمة.", color = observatory.ink(Color.White).copy(alpha = 0.65f), fontSize = 13.sp)
        if (list.isEmpty()) {
            Text("لا توجد أعمال متوقفة 👏", color = observatory.ink(Color.White), modifier = Modifier.padding(vertical = 16.dp))
            return@IDialog
        }
        LazyColumn(Modifier.heightIn(max = 520.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(list, key = { it.parentMetaId }) { e ->
                val days = ((now - e.lastUpdatedEpochMs) / 86_400_000L).toInt()
                val pct = if (e.durationMs > 0) (e.lastPositionMs * 100 / e.durationMs).toInt().coerceIn(0, 100) else 0
                Row(
                    Modifier.fillMaxWidth().clip(observatory.shape(14.dp)).background(observatory.ink(Color.White).copy(alpha = 0.05f)).padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.width(52.dp).aspectRatio(2f / 3f).clip(observatory.shape(8.dp)).background(observatory.ink(Color.White).copy(alpha = 0.06f))) {
                        (e.poster ?: e.background)?.let { AsyncImage(it, null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize()) }
                    }
                    Column(Modifier.weight(1f).padding(horizontal = 10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(e.title, color = observatory.ink(Color.White), fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        val where = if (e.seasonNumber != null && e.episodeNumber != null) "الموسم ${e.seasonNumber} · الحلقة ${e.episodeNumber}" else "فيلم"
                        Text("$where · $pct٪ · منذ $days يوماً", color = observatory.ink(Color.White).copy(alpha = 0.6f), fontSize = 12.sp)
                    }
                    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        IButton("إكمال") {
                            val type = if (e.parentMetaType == "movie") "movie" else "series"
                            com.nuvio.app.core.deeplink.handleAppUrl(com.nuvio.app.core.deeplink.buildMetaDeepLinkUrl(type, e.parentMetaId))
                            onDismiss()
                        }
                        Text("إخفاء", color = observatory.ink(Color.White).copy(alpha = 0.5f), fontSize = 12.sp, modifier = Modifier.clickable { LuxoUnfinished.hide(e.parentMetaId) }.padding(4.dp))
                    }
                }
            }
        }
    }
}
