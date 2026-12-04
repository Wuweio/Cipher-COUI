plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeCompiler)
}

dependencies {
    implementation(project(":shared"))
    implementation(libs.androidx.activity)
    implementation("androidx.appcompat:appcompat:1.7.1")
}

android {
    namespace = "com.cipher.coui"
    buildToolsVersion = "37.0.0"
    compileSdk = 37
    defaultConfig {
        applicationId = "com.cipher.coui"
        minSdk = 33
        targetSdk = 37
        versionCode = 20
        versionName = "1.1.9"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
}
