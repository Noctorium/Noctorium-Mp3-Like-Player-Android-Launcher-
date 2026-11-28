/**
 * The versions are the phone app's, stated here because this is the root project when it is built on its own; inside
 * Noctorium-Mobile its root states them, and `launcher/` applies the plugins without a version.
 */
plugins {
    id("com.android.library") version "8.7.3" apply false
    kotlin("android") version "2.1.21" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.1.21" apply false
}
