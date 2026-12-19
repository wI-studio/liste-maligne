// Top-level build file. Plugin versions are pinned here so every module
// (and every GitHub Actions run) uses exactly the same toolchain:
// Android Gradle Plugin 8.5.2 + Kotlin 2.0.20 + Compose compiler 2.0.20.
plugins {
    id("com.android.application") version "8.5.2" apply false
    id("org.jetbrains.kotlin.android") version "2.0.20" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.0.20" apply false
}
