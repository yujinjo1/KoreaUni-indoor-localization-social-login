// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    id("com.google.gms.google-services") version "4.4.4" apply false

}

// Firebase용 Google Services 플러그인 classpath 추가
buildscript {
    dependencies {
        classpath("com.google.gms:google-services:4.4.2")
    }
}