import java.util.Properties

plugins {
    id("com.android.application")
}

fun loadProps(): Properties {
    val result = Properties()
    val defaults = rootProject.file("local.defaults.properties")
    if (defaults.exists()) {
        defaults.inputStream().use { result.load(it) }
    }
    val local = rootProject.file("local.properties")
    if (local.exists()) {
        local.inputStream().use { result.load(it) }
    }
    return result
}

val localProps = loadProps()

fun prop(name: String, fallback: String): String {
    val raw = localProps.getProperty(name, fallback) ?: fallback
    return raw
        .replace("\\", "\\\\")
        .replace("\"", "\\\"")
        .replace("\r", "")
        .replace("\n", "")
}

android {
    namespace = "org.me.gcu.aidan_traffic"
    compileSdk = 35

    defaultConfig {
        applicationId = "org.me.gcu.aidan_traffic"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        buildConfigField("String", "TRAFFIC_CLIENT_ID", "\"${prop("TRAFFIC_CLIENT_ID", "YOUR_ID_HERE")}\"")
        buildConfigField("String", "TRAFFIC_CLIENT_KEY", "\"${prop("TRAFFIC_CLIENT_KEY", "YOUR_KEY_HERE")}\"")
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        buildConfig = true
    }
}

dependencies {
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.constraintlayout:constraintlayout:2.2.0")
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    implementation("androidx.lifecycle:lifecycle-viewmodel:2.8.7")
    implementation("androidx.lifecycle:lifecycle-livedata:2.8.7")
    implementation("androidx.fragment:fragment:1.8.5")
    implementation("androidx.activity:activity:1.9.3")
    implementation("com.google.android.gms:play-services-location:21.3.0")
}
