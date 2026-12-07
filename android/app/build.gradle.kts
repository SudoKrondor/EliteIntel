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
        // Placeholder until the store listing is decided (docs/MOBILE_HUD.md, open questions). It can change freely
        // until the first upload to Play, and never after.
        applicationId = "io.github.sudokrondor.eliteintel.hud"
        minSdk = 28
        // 37 brings Android 17's local network permission, which the app asks for (see LocalNetworkPermission).
        targetSdk = 37
        versionCode = 1
        versionName = "0.1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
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
    implementation(libs.okhttp)
    implementation(libs.zxing.core)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.coroutines.android)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}
