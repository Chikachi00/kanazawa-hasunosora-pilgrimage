import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.serialization")
}

val localProps = Properties().apply {
    val lpFile = rootProject.file("local.properties")
    if (lpFile.exists()) {
        lpFile.inputStream().use { load(it) }
    }
}

android {
    namespace = "com.chikachi.hasunosora.pilgrimage"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.chikachi.hasunosora.pilgrimage"
        minSdk = 24
        targetSdk = 35
        versionCode = 41
        versionName = "1.3.2"

        ndk {
            abiFilters += listOf("arm64-v8a", "armeabi-v7a")
        }
    }

    signingConfigs {
        getByName("debug") {
            enableV1Signing = true
            enableV2Signing = true
            enableV3Signing = true
        }
        create("release") {
            val ksFile = file("${System.getProperty("user.home")}/.android/hasunosora-release.jks")
            val ksPass = System.getenv("HASUNOSORA_KS_PASS")
                ?: localProps.getProperty("hasunosora.ks.pass")
            if (ksFile.exists() && !ksPass.isNullOrBlank()) {
                storeFile = ksFile
                storePassword = ksPass
                keyAlias = "hasunosora"
                keyPassword = ksPass
            }
            enableV1Signing = true
            enableV2Signing = true
            enableV3Signing = true
        }
    }

    buildTypes {
        release {
            val ksFile = file("${System.getProperty("user.home")}/.android/hasunosora-release.jks")
            if (ksFile.exists()) {
                signingConfig = signingConfigs.getByName("release")
            }
            isMinifyEnabled = true
            isShrinkResources = true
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

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
    }
}

val syncSharedData by tasks.registering(Copy::class) {
    from(rootProject.file("../../data"))
    include("*.json")
    into(file("src/main/assets/data"))
}

tasks.named("preBuild") {
    dependsOn(syncSharedData)
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.12.01")
    implementation(composeBom)

    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")

    // MapLibre Native Android SDK (Open-source vector & raster maps, no API key required)
    implementation("org.maplibre.gl:android-sdk:11.6.1")

    // JSON parsing & DataStore for local check-in persistence
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.3")
    implementation("androidx.datastore:datastore-preferences:1.1.1")

    // Unit testing
    testImplementation("junit:junit:4.13.2")
}
