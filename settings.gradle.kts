/**
 * Noctorium Player mode: the phone as a music player, built and tested here on its own.
 *
 * The library needs nothing of Noctorium's core: the phone app hands it the song playing and the buttons through
 * [app.noctorium.launcher.PlayerHomeMusic], as Noctorium-Android-TV's screens are handed theirs.
 */
pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "noctorium-player-launcher"

include(":launcher")
