package com.nuvio.app.features.addons

internal object TestNetwork {
    var fetch: suspend (String) -> String = { error("No test response") }
}
internal suspend fun httpGetText(url: String): String = TestNetwork.fetch(url)
