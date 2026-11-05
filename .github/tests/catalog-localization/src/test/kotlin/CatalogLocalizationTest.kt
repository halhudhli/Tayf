package com.nuvio.app.features.luxo

import com.nuvio.app.features.addons.TestNetwork
import com.nuvio.app.features.home.MetaPreview
import com.nuvio.app.features.tmdb.TestSettings
import com.nuvio.app.features.tmdb.TmdbSettingsRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import java.util.concurrent.atomic.AtomicInteger
import kotlin.test.*

class CatalogLocalizationTest {
    private val payload = """{"movie_results":[{"id":42,"title":"العنوان العربي","poster_path":"/poster.jpg"}]}"""

    @Test fun `slow metadata cannot block catalog and repeated requests are coalesced`() = runBlocking {
        TmdbSettingsRepository.settings = TestSettings()
        val release = CompletableDeferred<Unit>()
        val calls = AtomicInteger()
        TestNetwork.fetch = { calls.incrementAndGet(); release.await(); payload }
        val item = MetaPreview("tt900001")
        try {
            repeat(4) { assertEquals(item, withTimeout(1_000) { LuxoCatalogLocalizer.localize(listOf(item)).single() }) }
            withTimeout(2_000) { while (calls.get() != 1) delay(10) }
            assertEquals("Original", LuxoCatalogLocalizer.cachedItems(listOf(item)).single().name)
        } finally { release.complete(Unit) }
        withTimeout(2_000) {
            while (LuxoCatalogLocalizer.cachedItems(listOf(item)).single().name == "Original") delay(10)
        }
        val translated = LuxoCatalogLocalizer.cachedItems(listOf(item)).single()
        assertEquals("العنوان العربي", translated.name)
        assertEquals("addon-poster", translated.rawPosterUrl)
        assertEquals(1, calls.get())
    }

    @Test fun `failed metadata can retry and successful enrichment notifies observers`() = runBlocking {
        TmdbSettingsRepository.settings = TestSettings()
        val calls = AtomicInteger()
        val first = CompletableDeferred<Unit>()
        TestNetwork.fetch = { if (calls.incrementAndGet() == 1) { first.complete(Unit); error("Temporary failure") }; payload }
        val item = MetaPreview("tt900002")
        LuxoCatalogLocalizer.localize(listOf(item))
        withTimeout(2_000) { first.await() }
        val revision = LuxoCatalogLocalizer.revision.value
        withTimeout(3_000) {
            while (LuxoCatalogLocalizer.cachedItems(listOf(item)).single().name == "Original") {
                LuxoCatalogLocalizer.localize(listOf(item)); delay(30)
            }
        }
        assertEquals(2, calls.get())
        assertTrue(LuxoCatalogLocalizer.revision.value > revision)
    }

    @Test fun `disabled localization and new languages do not reuse another language`() = runBlocking {
        val item = MetaPreview("tt900003")
        val calls = AtomicInteger()
        TestNetwork.fetch = { calls.incrementAndGet(); payload }
        TmdbSettingsRepository.settings = TestSettings(enabled = false)
        assertEquals(item, LuxoCatalogLocalizer.localize(listOf(item)).single())
        assertEquals(0, calls.get())
        TmdbSettingsRepository.settings = TestSettings()
        LuxoCatalogLocalizer.localize(listOf(item))
        withTimeout(2_000) { while (LuxoCatalogLocalizer.cachedItems(listOf(item)).single().name == "Original") delay(10) }
        TmdbSettingsRepository.settings = TestSettings(language = "en")
        assertEquals(item, LuxoCatalogLocalizer.cachedItems(listOf(item)).single())
        TmdbSettingsRepository.settings = TestSettings()
    }
}
