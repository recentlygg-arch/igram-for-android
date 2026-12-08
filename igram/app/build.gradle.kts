plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.igram.app"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.igram.app"
        minSdk = 33            // Android 13+
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        val apiId = (project.findProperty("TG_API_ID") as String?) ?: "0"
        val apiHash = (project.findProperty("TG_API_HASH") as String?) ?: ""
        buildConfigField("int", "TG_API_ID", apiId)
        buildConfigField("String", "TG_API_HASH", "\"$apiHash\"")

        ndk { abiFilters += listOf("arm64-v8a", "x86_64") }
    }

    buildFeatures { compose = true; buildConfig = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    packaging { jniLibs { useLegacyPackaging = false } }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.09.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.animation:animation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.activity:activity-compose:1.9.2")
    implementation("androidx.core:core-ktx:1.13.1")
}
