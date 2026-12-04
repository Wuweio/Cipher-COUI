plugins {
    alias(libs.plugins.androidKotlinMultiplatformLibrary)
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.kotlinSerialization)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.composeMultiplatform)
}

group = "com.cipher"
version = "1.1.9"

kotlin {
    jvmToolchain(21)
    android {
        namespace = "com.cipher.coui.shared"
        buildToolsVersion = "37.0.0"
        compileSdk { version = release(37) { minorApiLevel = 0 } }
        minSdk = 33
        androidResources.enable = true
    }
    sourceSets {
        commonMain.dependencies {
            implementation("io.github.suqi8.coui.kmp:coui-ui:2.1.0")
            implementation("io.github.suqi8.coui.kmp:coui-preference:2.1.0")
            implementation("io.github.suqi8.coui.kmp:coui-icons:2.1.0")
            implementation("io.github.suqi8.coui.kmp:coui-blur:2.1.0")
            implementation("io.github.suqi8.coui.kmp:coui-nav:2.1.0")
            implementation("io.github.suqi8.coui.kmp:coui-squircle:2.1.0")
            implementation(libs.androidx.navigationevent)
            implementation(libs.kotlinx.serialization.core)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.jetbrains.compose.foundation)
        }
        androidMain.dependencies {
            implementation(libs.androidx.activity)
            implementation("androidx.appcompat:appcompat:1.7.1")
            implementation("androidx.biometric:biometric:1.1.0")
        }
    }
}
