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

rootProject.name = "kmp-ui-studio"

include(":composeApp")
include(":ui-studio-core")
include(":ui-studio-app")
include(":androidApp")
