package com.nuvio.app.features.updater

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray

internal data class UpdateMetadataResponse(val status: Int, val body: String)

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
    @SerialName("browser_download_url") val browserDownloadUrl: String = "",
    /** Authenticated asset API URL, including for private repositories. */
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


/** Credentials are attached only to the initial GitHub API request. */
internal fun tayfGitHubHeaders(accept: String, token: String = TayfUpdateConfig.TOKEN): Map<String, String> = buildMap {
    put("Accept", accept)
    put("User-Agent", "TaifApp")
    put("X-GitHub-Api-Version", "2022-11-28")
    if (token.isNotBlank()) put("Authorization", "Bearer $token")
}

internal fun isGitHubUpdateAssetUrl(url: String, owner: String, repository: String): Boolean =
    Regex("https://api\\.github\\.com/repos/" + Regex.escape(owner) + "/" + Regex.escape(repository) + "/releases/assets/[1-9][0-9]*").matches(url)

internal fun shouldCheckTaifUpdate(now: Long, last: Long): Boolean =
    last <= 0L || now < last || now - last >= 6L * 60L * 60L * 1000L

private val updateReleaseJson = Json { ignoreUnknownKeys = true; isLenient = true }

internal fun decodeTayfUpdate(responseBody: String, channel: UpdateChannel, supportedAbis: List<String>,
    applicationId: String, owner: String, repository: String): AppUpdate? {
    val releases = if (updateReleaseJson.parseToJsonElement(responseBody) is JsonArray)
        updateReleaseJson.decodeFromString<List<GitHubReleaseDto>>(responseBody)
    else listOf(updateReleaseJson.decodeFromString<GitHubReleaseDto>(responseBody))
    return ReleaseSelector.eligibleReleases(releases, channel).mapNotNull { release ->
        val trusted = release.assets.filter { asset ->
            asset.apiUrl?.let { isGitHubUpdateAssetUrl(it, owner, repository) } == true && asset.name.endsWith(".apk", true)
        }
        val version = VersionUtils.normalize(release.tagName)
        val named = trusted.filter { it.name == "Taif-$version.apk" || it.name.startsWith("Taif-$version-") }
        val asset = supportedAbis.firstNotNullOfOrNull { abi ->
            named.firstOrNull { it.name.endsWith("-$abi.apk") || it.name.endsWith("-$abi-TV.apk") }
        } ?: named.firstOrNull { it.name == "Taif-$version.apk" || it.name.endsWith("-universal.apk") }
            ?: named.firstOrNull()
        val legacy = if (asset == null) selectTayfUpdateAsset(trusted, applicationId, supportedAbis) else null
        val selected = asset ?: legacy?.asset ?: return@mapNotNull null
        AppUpdate(
            tag = release.tagName.orEmpty(),
            title = release.name?.takeIf { it.isNotBlank() } ?: release.tagName.orEmpty(),
            notes = release.body.orEmpty(), releaseUrl = release.htmlUrl,
            assetName = selected.name, assetUrl = selected.apiUrl!!,
            assetSizeBytes = selected.size, versionCode = legacy?.identity?.versionCode,
        )
    }.let { updates ->
        // Keep compatibility with the previous package-qualified feed. New Taif assets
        // use numeric tag comparison; the APK versionCode is verified before install.
        if (updates.all { it.versionCode != null }) updates.maxByOrNull { it.versionCode!! }
        else updates.maxByOrNull { VersionUtils.parse(it.tag)!! }
    }
}
