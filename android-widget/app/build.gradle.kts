import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

// Address of the camera hub: hub.url=http://192.168.1.50 in local.properties (git-ignored)
val localProps = Properties().apply {
    rootProject.file("local.properties").takeIf { it.exists() }?.inputStream()?.use { load(it) }
}
val hubUrl: String = localProps.getProperty("hub.url", "http://greenguardian.local")

android {
    namespace = "com.example.pflanzenwidget"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.pflanzenwidget"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
        buildConfigField("String", "HUB_URL", "\"$hubUrl\"")
    }

    buildFeatures {
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.12.0")
}
