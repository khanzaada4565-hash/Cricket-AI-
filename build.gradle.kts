plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "com.arbazkhan.cricketai"
    compileSdk = 34
    defaultConfig {
        applicationId = "com.arbazkhan.cricketai"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0 by ARBAZ KHAN"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}
dependencies {
    implementation("com.google.mlkit:pose-detection:18.0.0-beta4")
}
