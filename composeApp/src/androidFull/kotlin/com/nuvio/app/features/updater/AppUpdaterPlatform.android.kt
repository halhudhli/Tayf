package com.nuvio.app.features.updater

actual object AppUpdaterPlatform {
    internal actual suspend fun requestUpdateMetadata(url: String): UpdateMetadataResponse = AndroidAppUpdaterPlatform.requestUpdateMetadata(url)
    internal actual fun getLastUpdateCheck(): Long = AndroidAppUpdaterPlatform.getLastUpdateCheck()
    internal actual fun setLastUpdateCheck(time: Long) = AndroidAppUpdaterPlatform.setLastUpdateCheck(time)
    actual val isSupported: Boolean = true
    actual val isDebugBuild: Boolean
        get() = AndroidAppUpdaterPlatform.isDebugBuild()

    actual fun getApplicationId(): String? = AndroidAppUpdaterPlatform.getApplicationId()

    actual fun getSupportedAbis(): List<String> = AndroidAppUpdaterPlatform.getSupportedAbis()

    actual fun getIgnoredTag(): String? = AndroidAppUpdaterPlatform.getIgnoredTag()

    actual fun setIgnoredTag(tag: String?) {
        AndroidAppUpdaterPlatform.setIgnoredTag(tag)
    }

    actual fun getUpdateChannel(): String? = AndroidAppUpdaterPlatform.getUpdateChannel()

    actual fun setUpdateChannel(channel: String) {
        AndroidAppUpdaterPlatform.setUpdateChannel(channel)
    }

    actual fun getWhatsNewCache(): String? = AndroidAppUpdaterPlatform.getWhatsNewCache()

    actual fun setWhatsNewCache(payload: String?) {
        AndroidAppUpdaterPlatform.setWhatsNewCache(payload)
    }

    actual fun deleteDownloadedApk(path: String) {
        AndroidAppUpdaterPlatform.deleteDownloadedApk(path)
    }

    actual suspend fun downloadApk(
        assetUrl: String,
        assetName: String,
        onProgress: (downloadedBytes: Long, totalBytes: Long?) -> Unit,
    ): Result<String> = AndroidAppUpdaterPlatform.downloadApk(assetUrl, assetName, onProgress)

    actual fun canRequestPackageInstalls(): Boolean = AndroidAppUpdaterPlatform.canRequestPackageInstalls()

    actual fun openUnknownSourcesSettings() {
        AndroidAppUpdaterPlatform.openUnknownSourcesSettings()
    }

    actual fun installDownloadedApk(path: String): Result<Unit> = AndroidAppUpdaterPlatform.installDownloadedApk(path)
}
