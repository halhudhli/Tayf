package com.nuvio.app.features.updater

import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import kotlin.test.*

class TayfDistributionTest {
    private val app = "com.luxo.newapp.debug"
    private val owner = "halhudhli"
    private val repo = "Tayf"
    private fun asset(code: Long, abi: String = "arm64-v8a", id: String = app): GitHubAssetDto {
        val name = "Tayf-$id-$code-$abi.apk"
        return GitHubAssetDto(name, "https://github.com/$owner/$repo/releases/download/v1.0.0+$code/$name", apiUrl = "https://api.github.com/repos/$owner/$repo/releases/assets/$code")
    }
    private fun release(code: Long, beta: Boolean = false, id: String = app) = GitHubReleaseDto(
        tagName = "v1.0.0${if (beta) "-beta" else ""}+$code", prerelease = beta, assets = listOf(asset(code, id = id)),
    )
    private fun decode(releases: List<GitHubReleaseDto>, channel: UpdateChannel = UpdateChannel.STABLE): AppUpdate? =
        decodeTayfUpdate(Json.encodeToString(ListSerializer(GitHubReleaseDto.serializer()), releases), channel, listOf("arm64-v8a"), app, owner, repo)

    @Test fun `request headers are public and contain no credential`() {
        val headers = tayfGitHubHeaders("application/vnd.github+json")
        assertEquals(setOf("Accept", "User-Agent", "X-GitHub-Api-Version"), headers.keys)
        assertFalse(headers.keys.any { it.equals("authorization", ignoreCase = true) })
    }

    @Test fun `same-name builds update by increasing Android version code`() {
        assertTrue(isTayfUpdateNewer(102, 101, "v1.0.0+102", "1.0.0"))
        assertFalse(isTayfUpdateNewer(101, 101, "v99.0.0", "1.0.0"))
        assertFalse(isTayfUpdateNewer(100, 101, "v99.0.0", "1.0.0"))
    }

    @Test fun `release package cannot update the installed debug package`() {
        assertNull(selectTayfUpdateAsset(listOf(asset(102, id = "com.luxo.newapp")), app, listOf("arm64-v8a")))
        assertNull(decode(listOf(release(102, id = "com.luxo.newapp"))))
    }

    @Test fun `native ABI is preferred and unsupported APKs have no arbitrary fallback`() {
        val choices = listOf(asset(102, "universal"), asset(102, "armeabi-v7a"), asset(102, "arm64-v8a"))
        assertEquals("arm64-v8a", selectTayfUpdateAsset(choices, app, listOf("arm64-v8a", "armeabi-v7a"))?.identity?.abi)
        assertNull(selectTayfUpdateAsset(listOf(asset(102, "armeabi-v7a")), app, listOf("x86_64")))
        assertEquals("universal", selectTayfUpdateAsset(listOf(asset(102, "universal")), app, listOf("x86_64"))?.identity?.abi)
    }

    @Test fun `latest compatible build is selected regardless of tag build-metadata order`() {
        assertEquals(103L, decode(listOf(release(101), release(103), release(102)))?.versionCode)
        assertEquals(101L, decode(listOf(release(103, id = "com.luxo.newapp"), release(101)))?.versionCode)
    }

    @Test fun `stable ignores prereleases and drafts while beta can receive them`() {
        val releases = listOf(release(101), release(102, beta = true), release(103).copy(draft = true))
        assertEquals(101L, decode(releases)?.versionCode)
        assertEquals(102L, decode(releases, UpdateChannel.BETA)?.versionCode)
    }

    @Test fun `only private asset API URLs in the trusted repository can receive credentials`() {
        val candidate = release(102)
        assertEquals(candidate.assets.single().apiUrl, decode(listOf(candidate))?.assetUrl)
        listOf("https://api.github.com/private-asset", "https://api.github.com.evil.test/asset", "http://api.github.com/repos/$owner/$repo/releases/assets/12",
            "https://api.github.com/repos/$owner/other/releases/assets/12", "https://api.github.com/repos/$owner/$repo/releases/assets/../12").forEach { url ->
            assertNull(decode(listOf(candidate.copy(assets = listOf(candidate.assets.single().copy(apiUrl = url))))))
        }
    }

    @Test fun `legacy unqualified files and invalid version codes are not offered`() {
        assertNull(parseTayfApkIdentity("Luxo-1.0.1-arm64-v8a.apk"))
        assertNull(parseTayfApkIdentity("Tayf-$app-0-arm64-v8a.apk"))
        assertNull(parseTayfApkIdentity("Tayf-$app-9999999999-arm64-v8a.apk"))
        assertNull(selectTayfUpdateAsset(listOf(asset(102)), "", listOf("arm64-v8a")))
    }

    @Test fun `untrusted preferred asset cannot hide a valid authenticated fallback`() {
        val unsafe = asset(103).copy(apiUrl = "https://example.com/update.apk")
        val universal = asset(102, "universal")
        val candidate = release(103).copy(assets = listOf(unsafe, universal))
        val selected = decode(listOf(candidate))
        assertEquals(universal.name, selected?.assetName)
        assertEquals(102L, selected?.versionCode)
    }
}
