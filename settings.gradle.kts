@file:Suppress("UnstableApiUsage")

rootProject.name = "Pinkt"

pluginManagement {
    includeBuild("build-logic")
    repositories {
        maven(url = "https://maven.google.com/") {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

plugins {
    id("com.fibelatti.settings")
}

include(":app")
include(":core")
include(":core-android")
include(":ui")
