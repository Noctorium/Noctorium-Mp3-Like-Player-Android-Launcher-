/**
 * Noctorium Player mode: a home screen that is only Noctorium, for a phone kept as a music player.
 *
 * An Android library rather than an app of its own, as Noctorium-Android-TV is: Noctorium-Mobile includes this as
 * :launcher (from ../Noctorium-Mp3-Like-Player-Android-Launcher-, or its launcher/ submodule) and shows
 * [app.noctorium.launcher.PlayerHome] from a home-screen activity that stays switched off until it is asked for.
 */
plugins {
    id("com.android.library")
    kotlin("android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "app.noctorium.launcher"
    compileSdk = 35

    defaultConfig {
        minSdk = 26
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildFeatures {
        compose = true
    }

    testOptions.unitTests.isIncludeAndroidResources = true
    // A picture of Player mode, when asked for with -Pscreenshots=<folder>.
    testOptions.unitTests.all { test ->
        (project.findProperty("screenshots") as String?)?.let {
            test.systemProperty("noctorium.screenshots", file(it).absolutePath)
            test.systemProperty("roborazzi.test.record", "true")
        }
    }
}

kotlin {
    jvmToolchain(21)
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_11)
    }
}

dependencies {
    // The phone app's Compose, so the two agree.
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.2")

    testImplementation(kotlin("test"))
    testImplementation("org.robolectric:robolectric:4.14.1")
    testImplementation("androidx.compose.ui:ui-test-junit4")
    testImplementation("androidx.test.ext:junit:1.2.1")
    testImplementation("io.github.takahirom.roborazzi:roborazzi:1.46.1")
    testImplementation("io.github.takahirom.roborazzi:roborazzi-compose:1.46.1")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
