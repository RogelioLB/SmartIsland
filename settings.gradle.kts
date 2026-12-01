/*
 * Smart Island (2026)
 * © Animesh Gupta — github.com/agupta07505
 * Licensed under the GNU GPL v3 License
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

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
        // Google Home APIs SDK (play-services-home 17.x) is not on Google Maven: download
        // home.android.sdk_<version>.zip from developers.home.google.com and unzip it into libs/google-home-sdk.
        maven {
            url = uri("libs/google-home-sdk")
            content {
                includeModule("com.google.android.gms", "play-services-home")
                includeModule("com.google.android.gms", "play-services-home-types")
            }
        }
    }
}

rootProject.name = "Smart Island"
include(":app")
include(":baselineprofile")
