// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    // KSP (para ROOM): se declara aquí con apply false y se aplica en app/build.gradle.kts
    alias(libs.plugins.ksp) apply false
}