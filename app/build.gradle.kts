plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.serialization")
}

val versionNameProp = (project.findProperty("skinrVersion") as String?) ?: "1.0.0"
val versionCodeProp = (project.findProperty("skinrVersionCode") as String?)?.toIntOrNull() ?: 1

android {
    namespace = "cz.vanousek.skinr"
    compileSdk = 35

    defaultConfig {
        applicationId = "cz.vanousek.skinr"
        minSdk = 27
        targetSdk = 35
        versionCode = versionCodeProp
        versionName = versionNameProp
    }

    val ksPath = System.getenv("SKINR_KEYSTORE")
    val hasKeystore = ksPath != null && file(ksPath).exists()

    signingConfigs {
        if (hasKeystore) {
            create("release") {
                storeFile = file(ksPath!!)
                storePassword = System.getenv("SKINR_KEYSTORE_PASSWORD")
                keyAlias = System.getenv("SKINR_KEY_ALIAS")
                keyPassword = System.getenv("SKINR_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.getByName(if (hasKeystore) "release" else "debug")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    lint {
        checkReleaseBuilds = false
        abortOnError = false
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.12.01")
    implementation(composeBom)
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
    implementation("androidx.palette:palette-ktx:1.0.0")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.3")
}
