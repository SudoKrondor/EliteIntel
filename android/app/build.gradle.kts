plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "elite.intel.hud"
    // 37.2, not 37: the current Compose libraries are built against Android 17's second minor release.
    compileSdk {
        version = release(37) {
            minorApiLevel = 2
        }
    }

    defaultConfig {
        // Final: the Play Console app is registered under this name (2026-12-07), and Play never lets it change.
        applicationId = "elite.intel.hud"
        minSdk = 28
        // 37 brings Android 17's local network permission, which the app asks for (see LocalNetworkPermission).
        targetSdk = 37
        // Raise versionCode by one for every upload to Play, whatever the track: Play refuses a code it has seen.
        versionCode = 3
        versionName = "1.1.1"
    }

    signingConfigs {
        // The upload key. Play App Signing keeps the key the app is really signed with; this one only proves an upload
        // came from us, and Google can replace it if it is lost. It never enters the repo: its four values come from
        // ~/.gradle/gradle.properties (see docs/MOBILE_HUD.md, Release).
        val store = providers.gradleProperty("eliteIntelHud.uploadStoreFile").orNull
        if (store != null) {
            create("upload") {
                storeFile = file(store)
                storePassword = providers.gradleProperty("eliteIntelHud.uploadStorePassword").get()
                keyAlias = providers.gradleProperty("eliteIntelHud.uploadKeyAlias").get()
                keyPassword = providers.gradleProperty("eliteIntelHud.uploadKeyPassword").get()
            }
        }
    }

    buildTypes {
        // WHY the suffix: a debug build is signed with the local debug key, Play's with Google's app signing key. Under
        // the same applicationId a sideloaded debug copy left anywhere on the phone (Private space included) makes Play
        // refuse to install. As elite.intel.hud.debug it installs beside the Play app instead.
        debug {
            applicationIdSuffix = ".debug"
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            // WHY the debug key without an upload key: the minified build can then be installed and tried on a phone
            // on any machine. Play refuses anything signed with a debug key, so such a build can never be uploaded.
            signingConfig = signingConfigs.findByName("upload") ?: signingConfigs.getByName("debug")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    // WHY no language split: the app speaks the PC's language, not the phone's. Split by language, Google Play would
    // install only the phone's strings, and a phone in English could never show Russian.
    bundle {
        language {
            enableSplit = false
        }
    }

    buildFeatures {
        compose = true
    }

    testOptions {
        unitTests.all {
            // The protocol's example messages, shared with the desktop's tests, so the two ends cannot drift apart.
            it.systemProperty(
                "elite.intel.mobilehud.fixtures",
                rootProject.projectDir.resolve("../docs/integration/mobile-hud-fixtures").canonicalPath,
            )
            // The app's own strings, and the desktop's labels they quote, so a renamed button on the PC fails here.
            it.systemProperty("elite.intel.hud.res", projectDir.resolve("src/main/res").canonicalPath)
            it.systemProperty(
                "elite.intel.desktop.i18n",
                rootProject.projectDir.resolve("../app/src/main/resources/i18n").canonicalPath,
            )
        }
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.foundation)
    implementation(libs.compose.ui)
    debugImplementation(libs.compose.ui.tooling)
    implementation(libs.camera.camera2)
    implementation(libs.camera.lifecycle)
    implementation(libs.camera.view)
    constraints {
        implementation(libs.androidx.fragment) {
            because("camera-view brings in fragment 1.1.0, which Google Play reports as outdated. The app uses none of it.")
        }
    }
    implementation(libs.okhttp)
    implementation(libs.zxing.core)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.coroutines.android)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}
