package com.nuvio.app.features.updater

import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import nuvio.composeapp.generated.resources.Res
import nuvio.composeapp.generated.resources.updates_github_api_error
import nuvio.composeapp.generated.resources.updates_rate_limited
import nuvio.composeapp.generated.resources.updates_source_unavailable
import nuvio.composeapp.generated.resources.updates_invalid_token
import org.jetbrains.compose.resources.getString

internal class NoChannelReleaseException : IllegalStateException()

internal const val GITHUB_API_BASE = "https://api.github.com"
internal val GITHUB_OWNER = TayfUpdateConfig.REPOSITORY.substringBefore('/')
internal val GITHUB_REPO = TayfUpdateConfig.REPOSITORY.substringAfter('/')

internal object AppUpdaterRepository {
    suspend fun getLatestChannelUpdate(channel: UpdateChannel): Result<AppUpdate> = runCatching {
        val response = AppUpdaterPlatform.requestUpdateMetadata(
            "$GITHUB_API_BASE/repos/$GITHUB_OWNER/$GITHUB_REPO/${releasePath(channel)}"
        )
        currentCoroutineContext().ensureActive()
        if (response.status == 429 || (response.status == 403 && response.body.contains("rate limit", ignoreCase = true))) {
            error(getString(Res.string.updates_rate_limited))
        }
        if (response.status in setOf(401, 403)) {
            error(getString(Res.string.updates_invalid_token))
        }
        if (response.status == 404) {
            error(getString(Res.string.updates_source_unavailable))
        }
        if (response.status !in 200..299) {
            error(getString(Res.string.updates_github_api_error, response.status))
        }
        selectUpdate(response.body, channel, AppUpdaterPlatform.getSupportedAbis(), AppUpdaterPlatform.getApplicationId().orEmpty())
            ?: throw NoChannelReleaseException()
    }

    // Stable checks use the published latest Release; review drafts never become updates.
    internal fun releasePath(channel: UpdateChannel): String =
        if (channel == UpdateChannel.STABLE) "releases/latest" else "releases?per_page=100"

    internal fun selectUpdate(
        responseBody: String,
        channel: UpdateChannel,
        supportedAbis: List<String>,
        applicationId: String = AppUpdaterPlatform.getApplicationId().orEmpty(),
    ): AppUpdate? {
        return decodeTayfUpdate(responseBody, channel, supportedAbis, applicationId, GITHUB_OWNER, GITHUB_REPO)
    }
}
