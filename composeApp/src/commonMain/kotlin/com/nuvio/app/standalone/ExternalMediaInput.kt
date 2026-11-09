package com.nuvio.app.standalone

/** Android intents are untrusted; this model is also exercised by the independent CI harness. */
internal fun externalMediaSource(raw: String?): String? {
    val text = raw?.trim()?.takeIf { it.length in 1..16384 && it.none { c -> c.code < 32 || c.isWhitespace() } } ?: return null
    val scheme = text.substringBefore(':', "").lowercase()
    if (scheme !in setOf("http", "https", "content")) return null
    if (!text.substringAfter(':').startsWith("//") || text.substringAfter("://").substringBefore('/').substringBefore('?').substringBefore('#').isBlank()) return null
    return scheme + text.substring(text.indexOf(':'))
}

internal fun externalMediaHeaders(raw: List<String>): Map<String, String> {
    val result = linkedMapOf<String, String>()
    val name = Regex("[!#$%&'*+.^_`|~0-9A-Za-z-]+")
    fun put(key: String, value: String) {
        val k = key.trim(); val v = value.trim()
        if (k.length in 1..128 && name.matches(k) && v.length <= 8192 && value.none { (it.code < 32 && it != '\t') || it.code == 127 }) result[k] = v
    }
    val bounded = raw.take(128)
    if (bounded.firstOrNull()?.contains(':') == true) bounded.forEach { line ->
        val i = line.indexOf(':'); if (i > 0) put(line.substring(0, i), line.substring(i + 1))
    } else bounded.chunked(2).forEach { pair -> if (pair.size == 2) put(pair[0], pair[1]) }
    return result
}

internal fun externalMediaPosition(value: Long): Long = value.coerceAtLeast(0L)
