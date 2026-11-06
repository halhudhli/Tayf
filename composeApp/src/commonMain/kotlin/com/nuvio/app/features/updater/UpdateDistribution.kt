package com.nuvio.app.features.updater

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray

@Serializable
internal data class GitHubReleaseDto(
    @SerialName("tag_name") val tagName: String? = null,
    val name: String? = null,
    val body: String? = null,
    val draft: Boolean = false,
    val prerelease: Boolean = false,
    @SerialName("html_url") val htmlUrl: String? = null,
    @SerialName("published_at") val publishedAt: String? = null,
    val assets: List<GitHubAssetDto> = emptyList(),
)

@Serializable
internal data class GitHubAssetDto(
    val name: String,
    @SerialName("browser_download_url") val browserDownloadUrl: String,
    /** Retained GitHub metadata. Downloads use the public browser URL only. */
    @SerialName("url") val apiUrl: String? = null,
    val size: Long? = null,
    @SerialName("content_type") val contentType: String? = null,
)

data class AppUpdate(
    val tag: String,
    val title: String,
    val notes: String,
    val releaseUrl: String?,
    val assetName: String,
    val assetUrl: String,
    val assetSizeBytes: Long?,
    val versionCode: Long? = null,
)

internal data class TayfApkIdentity(val applicationId: String, val versionCode: Long, val abi: String)
internal data class CompatibleTayfAsset(val asset: GitHubAssetDto, val identity: TayfApkIdentity)
private val tayfAssetPattern = Regex("^Tayf-([A-Za-z0-9_]+(?:\\.[A-Za-z0-9_]+)+)-([1-9][0-9]{0,9})-(arm64-v8a|armeabi-v7a|x86_64|x86|universal)\\.apk$")

internal fun parseTayfApkIdentity(name: String): TayfApkIdentity? {
    val match = tayfAssetPattern.matchEntire(name) ?: return null
    val code = match.groupValues[2].toLongOrNull()?.takeIf { it <= 2_100_000_000L } ?: return null
    return TayfApkIdentity(match.groupValues[1], code, match.groupValues[3])
}

internal fun selectTayfUpdateAsset(assets: List<GitHubAssetDto>, applicationId: String, supportedAbis: List<String>): CompatibleTayfAsset? {
    if (applicationId.isBlank()) return null
    val compatible = assets.mapNotNull { asset ->
        val identity = parseTayfApkIdentity(asset.name) ?: return@mapNotNull null
        if (identity.applicationId != applicationId) return@mapNotNull null
        CompatibleTayfAsset(asset, identity)
    }
    val newestCode = compatible.filter { it.identity.abi in supportedAbis || it.identity.abi == "universal" }
        .maxOfOrNull { it.identity.versionCode } ?: return null
    val newest = compatible.filter { it.identity.versionCode == newestCode }
    supportedAbis.forEach { abi -> newest.firstOrNull { it.identity.abi == abi }?.let { return it } }
    return newest.firstOrNull { it.identity.abi == "universal" }
}

internal fun isPublicUpdateAssetUrl(url: String, owner: String, repository: String): Boolean {
    val prefix = "https://github.com/$owner/$repository/releases/download/"
    return url.startsWith(prefix) && url.endsWith(".apk") && !url.contains("..") && !url.contains('?') && !url.contains('#') && !url.contains('\\') && !Regex("%2e|%2f|%5c|%00", RegexOption.IGNORE_CASE).containsMatchIn(url)
}

internal fun isTayfUpdateNewer(remoteCode: Long?, localCode: Long, remoteName: String, localName: String): Boolean =
    if (remoteCode != null) remoteCode > localCode else VersionUtils.isRemoteNewer(remoteName, localName)


/** Update access is public and credential-free. Secrets are confined to publishing CI. */
internal fun tayfGitHubHeaders(accept: String): Map<String, String> = mapOf(
    "Accept" to accept,
    "User-Agent" to "TayfApp",
    "X-GitHub-Api-Version" to "2022-11-28",
)

private val updateReleaseJson = Json { ignoreUnknownKeys = true; isLenient = true }

internal fun decodeTayfUpdate(responseBody: String, channel: UpdateChannel, supportedAbis: List<String>,
    applicationId: String, owner: String, repository: String): AppUpdate? {
    val releases = if (updateReleaseJson.parseToJsonElement(responseBody) is JsonArray)
        updateReleaseJson.decodeFromString<List<GitHubReleaseDto>>(responseBody)
    else listOf(updateReleaseJson.decodeFromString<GitHubReleaseDto>(responseBody))
    return ReleaseSelector.eligibleReleases(releases, channel).mapNotNull { release ->
        // An invalid preferred-ABI asset must not hide a valid universal fallback.
        val trustedAssets = release.assets.filter { asset ->
            isPublicUpdateAssetUrl(asset.browserDownloadUrl, owner, repository) &&
                asset.browserDownloadUrl.substringAfterLast('/') == asset.name
        }
        val compatible = selectTayfUpdateAsset(trustedAssets, applicationId, supportedAbis) ?: return@mapNotNull null
        val asset = compatible.asset
        AppUpdate(
            tag = release.tagName.orEmpty(),
            title = release.name?.takeIf { it.isNotBlank() } ?: release.tagName.orEmpty(),
            notes = release.body.orEmpty(), releaseUrl = release.htmlUrl,
            assetName = asset.name, assetUrl = asset.browserDownloadUrl,
            assetSizeBytes = asset.size, versionCode = compatible.identity.versionCode,
        )
    }.maxByOrNull { it.versionCode ?: 0L }
}
