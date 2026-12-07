// The phone HUD app (docs/MOBILE_HUD.md). Its own Gradle build, not part of the desktop's settings.gradle: a
// developer who never touches the phone app needs no Android SDK, and an Android Gradle Plugin upgrade can never
// move the desktop build to a new Gradle version.
pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "elite-intel-hud"
include(":app")
