package com.nuvio.app.features.updater

import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

/** No logging, disk cache, or interceptor that can restore credentials on redirects. */
internal fun createGitHubUpdateClient(): OkHttpClient = OkHttpClient.Builder()
    .connectTimeout(60, TimeUnit.SECONDS)
    .readTimeout(60, TimeUnit.SECONDS)
    .writeTimeout(60, TimeUnit.SECONDS)
    .followRedirects(true)
    .followSslRedirects(false)
    .build()

internal fun githubUpdateRequest(url: String, accept: String, token: String = TayfUpdateConfig.TOKEN): Request {
    val root = "https://api.github.com/repos/${TayfUpdateConfig.REPOSITORY}/releases"
    require(url == "$root/latest" || url == "$root?per_page=100" ||
        isGitHubUpdateAssetUrl(url, TayfUpdateConfig.REPOSITORY.substringBefore('/'), TayfUpdateConfig.REPOSITORY.substringAfter('/'))) {
        "Untrusted update API address"
    }
    return Request.Builder().url(url).apply {
        tayfGitHubHeaders(accept, token).forEach { (name, value) -> header(name, value) }
    }.build()
}
