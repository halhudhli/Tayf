plugins {
    kotlin("jvm") version "2.4.10"
    kotlin("plugin.serialization") version "2.4.10"
}
kotlin { jvmToolchain(17) }
dependencies {
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.10.2")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.10.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    testImplementation("com.squareup.okhttp3:mockwebserver:4.12.0")
    testImplementation(kotlin("test-junit"))
}
// Compile production catalog enrichment and pure intro models/selection/timing.
// Catalog-only stubs replace HTTP, TMDB settings and its UI data model.
val copyProduction by tasks.registering(Copy::class) {
    from("../../../composeApp/src/commonMain/kotlin/com/nuvio/app/features/luxo/LuxoCatalogLocalizer.kt")
    from("../../../composeApp/src/commonMain/kotlin/com/nuvio/app/features/splash/SplashSettingsModel.kt")
    from("../../../composeApp/src/commonMain/kotlin/com/nuvio/app/features/splash/TayfIntroSelection.kt")
    from("../../../composeApp/src/commonMain/kotlin/com/nuvio/app/features/splash/TayfIntroTiming.kt")
    from("../../../composeApp/src/commonMain/kotlin/com/nuvio/app/features/splash/TayfStudioLayout.kt")
    from("../../../composeApp/src/commonMain/kotlin/com/nuvio/app/features/updater/UpdateDistribution.kt")
    from("../../../composeApp/src/commonMain/kotlin/com/nuvio/app/features/updater/VersionUtils.kt")
    from("../../../composeApp/src/commonMain/kotlin/com/nuvio/app/features/updater/UpdateChannel.kt")
    from("../../../composeApp/src/commonMain/kotlin/com/nuvio/app/features/updater/ReleaseSelector.kt")
    from("../../../composeApp/src/androidMain/kotlin/com/nuvio/app/features/downloads/SegmentedDownloadState.kt")
    from("../../../composeApp/src/androidFull/kotlin/com/nuvio/app/features/updater/GitHubUpdateRequests.kt")
    from("../../../composeApp/src/commonMain/kotlin/com/nuvio/app/core/ui/TayfObservatoryLayout.kt")
    from("../../../composeApp/src/commonMain/kotlin/com/nuvio/app/features/splash/TayfPortalMotion.kt")
    from("../../../composeApp/src/commonMain/kotlin/com/nuvio/app/standalone/ExternalMediaInput.kt")
    into(layout.buildDirectory.dir("production"))
}
kotlin.sourceSets.main { kotlin.srcDir(layout.buildDirectory.dir("production")) }
tasks.named("compileKotlin") { dependsOn(copyProduction) }
tasks.test { testLogging { events("passed", "failed", "skipped") } }
