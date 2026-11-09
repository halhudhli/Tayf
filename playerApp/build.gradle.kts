plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeCompiler)
}

android {
    namespace = "com.tayf.player"
    compileSdk = libs.versions.android.compileSdk.get().toInt()
    compileSdkMinor = libs.versions.android.compileSdkMinor.get().toInt()
    val signingPath = providers.environmentVariable("TAYF_SIGNING_STORE_FILE").orNull
    val signingPassword = providers.environmentVariable("TAYF_SIGNING_STORE_PASSWORD").orNull
    val signingAlias = providers.environmentVariable("TAYF_SIGNING_KEY_ALIAS").orNull
    val signingKeyPassword = providers.environmentVariable("TAYF_SIGNING_KEY_PASSWORD").orNull
    val supplied = listOf(signingPath, signingPassword, signingAlias, signingKeyPassword)
    require(supplied.none { it != null } || supplied.all { it != null }) { "Incomplete stable player signing configuration" }
    require(!providers.environmentVariable("TAYF_REQUIRE_SIGNING").orNull.equals("true", true) || supplied.all { it != null }) { "Stable signing required" }
    signingConfigs.getByName("debug") {
        if (signingPath != null) {
            storeFile = rootProject.file(signingPath); storeType = "PKCS12"
            storePassword = signingPassword; keyAlias = signingAlias; this.keyPassword = signingKeyPassword
        }
    }
    defaultConfig {
        applicationId = "com.tayf.player"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = providers.environmentVariable("TAYF_BUILD_VERSION_CODE").orNull?.toInt() ?: 1
        versionName = providers.gradleProperty("taif.versionName").orNull ?: "1.0.0"
        ndk { abiFilters += providers.gradleProperty("luxo.abi").orElse("arm64-v8a").get().split(',') }
    }
    sourceSets.getByName("main").jniLibs.directories.add("../composeApp/src/full/jniLibs")
    packaging {
        resources.excludes += "/META-INF/{AL2.0,LGPL2.1}"
        jniLibs {
            useLegacyPackaging = true
            pickFirsts += listOf("lib/*/libc++_shared.so", "lib/*/libavcodec.so", "lib/*/libavutil.so", "lib/*/libswscale.so", "lib/*/libswresample.so")
        }
    }
    androidResources { noCompress += "cvr" }
    externalNativeBuild { cmake { path = file("../androidApp/src/main/cpp/CMakeLists.txt"); version = "3.22.1" } }
    buildTypes.getByName("debug") { isDebuggable = false; isJniDebuggable = false }
    compileOptions {
        isCoreLibraryDesugaringEnabled = true
        sourceCompatibility = JavaVersion.VERSION_11; targetCompatibility = JavaVersion.VERSION_11
    }
}
dependencies {
    implementation(project(":composeApp"))
    implementation(libs.androidx.appcompat)
    implementation(libs.compose.runtime)
    coreLibraryDesugaring(libs.desugar.jdk.libs)
}
