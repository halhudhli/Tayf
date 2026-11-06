package com.nuvio.app.features.downloads

/** Half-open ranges: each byte belongs to exactly one transfer. */
internal data class SegmentedPartState(val start: Long, val end: Long, val downloaded: Long = 0L)

internal fun splitSegmentedDownload(total: Long, connections: Int): List<SegmentedPartState> {
    require(total > 0 && connections in 1..32)
    val count = minOf(connections.toLong(), total).toInt()
    val size = total / count
    return List(count) { index ->
        val start = index * size
        SegmentedPartState(start, if (index == count - 1) total else start + size)
    }
}

/** Reject incomplete/corrupt metadata instead of treating missing bytes as downloaded. */
internal fun parseSegmentedResume(lines: List<String>, total: Long, fileLength: Long): List<SegmentedPartState>? {
    if (total <= 0 || fileLength < 0 || lines.firstOrNull()?.toLongOrNull() != total) return null
    val rows = lines.drop(1).filter(String::isNotBlank)
    if (rows.size !in 1..32) return null
    val parts = mutableListOf<SegmentedPartState>()
    var next = 0L
    for (row in rows) {
        val fields = row.split(',')
        if (fields.size != 3) return null
        val start = fields[0].trim().toLongOrNull() ?: return null
        val end = fields[1].trim().toLongOrNull() ?: return null
        val done = fields[2].trim().toLongOrNull() ?: return null
        if (start != next || end <= start || end > total || done !in 0..(end - start)) return null
        if (done > 0 && start + done > fileLength) return null
        parts += SegmentedPartState(start, end, done)
        next = end
    }
    return parts.takeIf { next == total }
}

internal fun matchesSegmentedRange(header: String?, from: Long, endInclusive: Long, total: Long): Boolean {
    val match = Regex("bytes (\\d+)-(\\d+)/(\\d+)").matchEntire(header?.trim().orEmpty()) ?: return false
    return match.groupValues[1].toLongOrNull() == from &&
        match.groupValues[2].toLongOrNull() == endInclusive &&
        match.groupValues[3].toLongOrNull() == total
}
