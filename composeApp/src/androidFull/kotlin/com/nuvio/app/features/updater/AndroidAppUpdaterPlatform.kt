package com.nuvio.app.features.updater

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import androidx.core.content.pm.PackageInfoCompat
import java.security.MessageDigest
import nuvio.composeapp.generated.resources.updates_rate_limited
import nuvio.composeapp.generated.resources.updates_invalid_token
import nuvio.composeapp.generated.resources.updates_source_unavailable
import nuvio.composeapp.generated.resources.updates_invalid_apk
import nuvio.composeapp.generated.resources.updates_incompatible_package
import nuvio.composeapp.generated.resources.updates_wrong_signer
import nuvio.composeapp.generated.resources.updates_older_apk
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import nuvio.composeapp.generated.resources.Res
import nuvio.composeapp.generated.resources.updates_download_failed_http
import nuvio.composeapp.generated.resources.updates_downloaded_file_missing
import nuvio.composeapp.generated.resources.updates_empty_download_body
import okhttp3.OkHttpClient
import okhttp3.Request
import org.jetbrains.compose.resources.getString
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit

object AndroidAppUpdaterPlatform {
    private const val preferencesName = "nuvio_updater"
    private const val ignoredTagKey = "ignored_release_tag"
    private const val updateChannelKey = "update_channel"
    private const val whatsNewCacheKey = "whats_new_cache"

    private val httpClient = createGitHubUpdateClient().newBuilder()
        .dns(com.nuvio.app.core.network.NuvioDns)
        .build()

    internal fun getLastUpdateCheck(): Long = preferences().getLong("last_update_check", 0L)
    internal fun setLastUpdateCheck(time: Long) { preferences().edit().putLong("last_update_check", time).apply() }

    internal suspend fun requestUpdateMetadata(url: String): UpdateMetadataResponse = withContext(Dispatchers.IO) {
        val request = githubUpdateRequest(url, "application/vnd.github+json")
        httpClient.newCall(request).execute().use { response ->
            currentCoroutineContext().ensureActive()
            val body = response.body ?: return@use UpdateMetadataResponse(response.code, "")
            val buffer = body.source()
            check(!buffer.request(2L * 1024L * 1024L + 1L)) { "Update metadata is too large" }
            UpdateMetadataResponse(response.code, buffer.readUtf8())
        }
    }

    private var appContext: Context? = null

    fun initialize(context: Context) {
        appContext = context.applicationContext
    }

    fun getApplicationId(): String? = appContext?.packageName

    fun getSupportedAbis(): List<String> = Build.SUPPORTED_ABIS?.toList().orEmpty()

    fun isDebugBuild(): Boolean {
        val context = appContext ?: return false
        return context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0
    }

    fun getIgnoredTag(): String? =
        preferences().getString(ignoredTagKey, null)

    fun setIgnoredTag(tag: String?) {
        preferences().edit().apply {
            if (tag == null) remove(ignoredTagKey) else putString(ignoredTagKey, tag)
        }.apply()
    }

    fun getUpdateChannel(): String? = preferences().getString(updateChannelKey, null)

    fun setUpdateChannel(channel: String) {
        preferences().edit().putString(updateChannelKey, channel).apply()
    }

    fun getWhatsNewCache(): String? = preferences().getString(whatsNewCacheKey, null)

    fun setWhatsNewCache(payload: String?) {
        preferences().edit().apply {
            if (payload == null) remove(whatsNewCacheKey) else putString(whatsNewCacheKey, payload)
        }.apply()
    }

    fun deleteDownloadedApk(path: String) {
        File(path).delete()
    }

    suspend fun downloadApk(
        assetUrl: String,
        assetName: String,
        onProgress: (downloadedBytes: Long, totalBytes: Long?) -> Unit,
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val context = requireContext()
            val safeName = assetName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
            val destination = File(File(context.cacheDir, "updates"), safeName)
            destination.parentFile?.mkdirs()
            if (destination.exists()) {
                destination.delete()
            }

            val request = githubUpdateRequest(assetUrl, "application/octet-stream")

            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val message = when {
                        response.code == 429 || (response.code == 403 && response.header("X-RateLimit-Remaining") == "0") ->
                            runBlocking { getString(Res.string.updates_rate_limited) }
                        response.code == 401 || response.code == 403 -> runBlocking { getString(Res.string.updates_invalid_token) }
                        response.code == 404 -> runBlocking { getString(Res.string.updates_source_unavailable) }
                        else -> runBlocking { getString(Res.string.updates_download_failed_http, response.code) }
                    }
                    error(message)
                }

                val body = response.body ?: error(runBlocking { getString(Res.string.updates_empty_download_body) })
                val totalBytes = body.contentLength().takeIf { it > 0L }
                body.byteStream().use { input ->
                    FileOutputStream(destination).use { output ->
                        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                        var downloadedBytes = 0L
                        while (true) {
                            currentCoroutineContext().ensureActive()
                            val read = input.read(buffer)
                            currentCoroutineContext().ensureActive()
                            if (read <= 0) break
                            output.write(buffer, 0, read)
                            downloadedBytes += read
                            onProgress(downloadedBytes, totalBytes)
                        }
                        check(totalBytes == null || downloadedBytes == totalBytes) { "Incomplete update download" }
                        output.flush()
                    }
                }
            }

            verifyInstalledAppUpdate(context, destination)
            destination.absolutePath
        }
    }

    fun canRequestPackageInstalls(): Boolean {
        val context = appContext ?: return false
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            try {
                context.packageManager.canRequestPackageInstalls()
            } catch (_: SecurityException) {
                false
            }
        } else {
            true
        }
    }

    fun openUnknownSourcesSettings() {
        val context = appContext ?: return
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val intent = Intent(
            Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
            Uri.parse("package:${context.packageName}"),
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }

    fun installDownloadedApk(path: String): Result<Unit> = runCatching {
        val context = requireContext()
        val apkFile = File(path)
        check(apkFile.exists()) { runBlocking { getString(Res.string.updates_downloaded_file_missing) } }

        verifyInstalledAppUpdate(context, apkFile)
        val apkUri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apkFile,
        )

        val intent = Intent(Intent.ACTION_VIEW)
            .setDataAndType(apkUri, "application/vnd.android.package-archive")
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

        context.startActivity(intent)
    }

    @Suppress("DEPRECATION")
    private fun verifyInstalledAppUpdate(context: Context, file: File) {
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) PackageManager.GET_SIGNING_CERTIFICATES
            else PackageManager.GET_SIGNATURES
        val archive = context.packageManager.getPackageArchiveInfo(file.absolutePath, flags)
            ?: error(runBlocking { getString(Res.string.updates_invalid_apk) })
        check(archive.packageName == context.packageName) {
            runBlocking { getString(Res.string.updates_incompatible_package) }
        }
        val installed = context.packageManager.getPackageInfo(context.packageName, flags)
        check(PackageInfoCompat.getLongVersionCode(archive) > PackageInfoCompat.getLongVersionCode(installed)) {
            runBlocking { getString(Res.string.updates_older_apk) }
        }
        val currentSigners = installed.signerFingerprints()
        check(currentSigners.isNotEmpty() && archive.signerFingerprints() == currentSigners) {
            runBlocking { getString(Res.string.updates_wrong_signer) }
        }
    }

    @Suppress("DEPRECATION")
    private fun PackageInfo.signerFingerprints(): Set<String> {
        val signers = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) signingInfo?.apkContentsSigners else signatures
        return signers.orEmpty().map { signature ->
            MessageDigest.getInstance("SHA-256").digest(signature.toByteArray())
                .joinToString("") { "%02x".format(it.toInt() and 0xff) }
        }.toSet()
    }

    private fun preferences() = requireContext().getSharedPreferences(preferencesName, Context.MODE_PRIVATE)

    private fun requireContext(): Context =
        requireNotNull(appContext) { "AndroidAppUpdaterPlatform.initialize must be called before use." }
}
