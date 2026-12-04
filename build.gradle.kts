// Top-level build file
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false

    id("com.google.gms.google-services") version "4.5.0" apply false

    // KSP for Room Database
    alias(libs.plugins.ksp) apply false
}