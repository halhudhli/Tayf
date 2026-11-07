package com.nuvio.app.features.tmdb

data class TestSettings(val enabled: Boolean = true, val language: String = "ar")
object TmdbSettingsRepository {
    var settings = TestSettings()
    fun snapshot() = settings
    fun effectiveApiKey() = "test-only-placeholder"
}
fun normalizeTmdbLanguage(language: String) = language
fun buildTmdbUrl(endpoint: String, apiKey: String, query: Map<String, String>) = endpoint + "?language=" + query["language"]
