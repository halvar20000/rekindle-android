// Rekindle: Galaxy-Watch-App (Wear OS). Bestätigt das Entsperren des Macs, wenn die Uhr am Handgelenk entsperrt ist.
// Gleiche applicationId und gleicher Schlüssel wie die Handy-App, sonst finden sich die beiden nicht (Data Layer).
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("com.android.application")
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_11
    }
}

android {
    namespace = "org.rekindle.phone.wear"
    compileSdk = 37
    defaultConfig {
        applicationId = "org.rekindle.phone"
        minSdk = 30 // Wear OS 3 (Galaxy Watch 4 und neuer)
        targetSdk = 37
        // Eigene Nummern neben der Handy-App: jedes Bundle im Play Store braucht eine eindeutige versionCode
        versionCode = 1_000_000 + (System.getenv("REKINDLE_VERSION_CODE")?.toIntOrNull() ?: 1)
        versionName = "0.1.0"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    signingConfigs {
        val uploadKeystore = System.getenv("REKINDLE_UPLOAD_KEYSTORE_FILE")
        if (!uploadKeystore.isNullOrEmpty()) {
            create("upload") {
                storeFile = file(uploadKeystore)
                storeType = "PKCS12"
                storePassword = System.getenv("REKINDLE_UPLOAD_PASSWORD")
                keyAlias = "rekindle-upload"
                keyPassword = System.getenv("REKINDLE_UPLOAD_PASSWORD")
            }
        }
        getByName("debug") {
            storeFile = rootProject.file("debug.keystore")
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
        }
    }
    buildTypes {
        getByName("debug") {
            signingConfig = signingConfigs.getByName("debug")
            applicationIdSuffix = ".debug"
        }
        getByName("release") {
            signingConfigs.findByName("upload")?.let { signingConfig = it }
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
        }
    }
    lint {
        abortOnError = false
        checkReleaseBuilds = false
    }
}

dependencies {
    implementation(libs.play.services.wearable)
}
