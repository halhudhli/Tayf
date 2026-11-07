package com.nuvio.app.features.updater

import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import java.util.UUID
import java.util.concurrent.TimeUnit
import kotlin.test.*

class TaifPrivateUpdateTransportTest {
    private val root = "https://api.github.com/repos/halhudhli/Tayf/releases"
    private fun decode(assets: List<GitHubAssetDto>, abis: List<String> = listOf("arm64-v8a")): AppUpdate? =
        decodeTayfUpdate(Json.encodeToString(ListSerializer(GitHubReleaseDto.serializer()), listOf(
            GitHubReleaseDto(tagName = "v1.0.57", assets = assets))), UpdateChannel.STABLE, abis,
            "com.luxo.newapp.debug", "halhudhli", "Tayf")
    private fun asset(name: String, id: Int) = GitHubAssetDto(name, apiUrl = "$root/assets/$id")

    @Test fun `numeric version ordering handles multi digit patches`() {
        assertTrue(isTayfUpdateNewer(null, 0, "v1.0.57", "1.0.9"))
        assertFalse(isTayfUpdateNewer(null, 0, "v1.0.9", "1.0.57"))
    }
    @Test fun `private release prefers device ABI and downloads the asset API URL`() {
        val selected = decode(listOf(asset("Taif-1.0.57-armeabi-v7a-TV.apk", 1), asset("Taif-1.0.57-arm64-v8a.apk", 2)))
        assertEquals("$root/assets/2", selected?.assetUrl)
        assertEquals("Taif-1.0.57-arm64-v8a.apk", selected?.assetName)
    }
    @Test fun `universal and first APK fallback work without browser URLs`() {
        assertEquals("$root/assets/3", decode(listOf(asset("Taif-1.0.57.apk", 3)), listOf("x86_64"))?.assetUrl)
        assertEquals("$root/assets/1", decode(listOf(asset("Taif-1.0.57-armeabi-v7a-TV.apk", 1)), listOf("x86"))?.assetUrl)
    }
    @Test fun `automatic checks are throttled for six hours across persisted launches`() {
        val now = 100_000_000L
        assertTrue(shouldCheckTaifUpdate(now, 0L))
        assertFalse(shouldCheckTaifUpdate(now, now - 1))
        assertFalse(shouldCheckTaifUpdate(now, now - 6L * 60 * 60 * 1000 + 1))
        assertTrue(shouldCheckTaifUpdate(now, now - 6L * 60 * 60 * 1000))
        assertTrue(shouldCheckTaifUpdate(now, now + 1))
    }
    @Test fun `empty credential omits authorization and private requests pin the repository`() {
        assertNull(githubUpdateRequest("$root/latest", "application/vnd.github+json", "").header("Authorization"))
        assertFailsWith<IllegalArgumentException> { githubUpdateRequest("https://example.com/update.apk", "application/octet-stream", UUID.randomUUID().toString()) }
        assertFailsWith<IllegalArgumentException> { githubUpdateRequest("https://api.github.com/repos/halhudhli/other/releases/assets/1", "application/octet-stream") }
    }
    @Test fun `production client drops authorization when redirect changes the origin`() {
        val initial = MockWebServer()
        val redirected = MockWebServer()
        try {
            initial.start(); redirected.start()
            redirected.enqueue(MockResponse().setBody("apk"))
            initial.enqueue(MockResponse().setResponseCode(302).addHeader("Location", redirected.url("/asset")))
            val credential = UUID.randomUUID().toString()
            val request = githubUpdateRequest("$root/assets/12", "application/octet-stream", credential)
                .newBuilder().url(initial.url("/api")).build()
            createGitHubUpdateClient().newCall(request).execute().use { assertEquals("apk", it.body?.string()) }
            assertEquals("Bearer $credential", initial.takeRequest(5, TimeUnit.SECONDS)?.getHeader("Authorization"))
            assertNull(redirected.takeRequest(5, TimeUnit.SECONDS)?.getHeader("Authorization"))
        } finally { initial.shutdown(); redirected.shutdown() }
    }
}
