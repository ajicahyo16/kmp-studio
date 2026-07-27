plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.androidLibrary)
}

// Force material3 alpha untuk M3 Expressive LoadingIndicator API di Android
configurations.all {
    resolutionStrategy {
        force("androidx.compose.material3:material3:1.4.0-alpha14")
        force("androidx.compose.material3:material3-android:1.4.0-alpha14")
    }
}

kotlin {
    jvm()
    androidTarget()
    listOf(iosX64(), iosArm64(), iosSimulatorArm64()).forEach { target ->
        target.binaries.framework {
            baseName = "ComposeApp"
            isStatic = true
        }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.material3)
            implementation(compose.ui)
            implementation(compose.components.resources)
            implementation(libs.compottie)
            implementation(libs.compottie.dot)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
        }
        androidMain.dependencies {
            implementation(libs.androidx.activity.compose)
            implementation("io.coil-kt.coil3:coil-compose:3.3.0")
            implementation("io.coil-kt.coil3:coil-svg:3.3.0")
            implementation("io.coil-kt.coil3:coil-network-okhttp:3.3.0")
            // Override material3 ke versi alpha yang mengandung M3 Expressive LoadingIndicator
            implementation("androidx.compose.material3:material3:1.4.0-alpha14")
        }
        jvmMain.dependencies {
            implementation("io.coil-kt.coil3:coil-compose:3.3.0")
            implementation("io.coil-kt.coil3:coil-svg:3.3.0")
            implementation("io.coil-kt.coil3:coil-network-okhttp:3.3.0")
        }
    }
}

android {
    namespace = "studio.shared"
    compileSdk = 36
    defaultConfig { minSdk = 24 }
}
