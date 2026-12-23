import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

// One stable release signing key, shared across machines so every build has the
// same signature. The keystore and its passwords live in keystore.properties
// (gitignored, shared out-of-band) — never committed, because this is a public
// repo. Without it, the release build falls back to the debug key.
val keystorePropsFile = rootProject.file("keystore.properties")
val keystoreProps = Properties().apply {
    if (keystorePropsFile.exists()) keystorePropsFile.inputStream().use { load(it) }
}

android {
    namespace = "com.exactsolutions.benchagent"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.exactsolutions.benchagent"
        minSdk = 24          // Huawei Mate 10 Lite is Android 8 (API 26); 24 keeps headroom
        targetSdk = 35
        versionCode = 3
        versionName = "0.1.2-test1"
    }

    signingConfigs {
        if (keystoreProps.isNotEmpty()) {
            create("release") {
                storeFile = rootProject.file(keystoreProps.getProperty("storeFile"))
                storePassword = keystoreProps.getProperty("storePassword")
                keyAlias = keystoreProps.getProperty("keyAlias")
                keyPassword = keystoreProps.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            // Sign with the shared release key when keystore.properties is present,
            // so the signature (and the QR provisioning checksum) is identical on
            // every machine. Falls back to the debug key if it is missing.
            signingConfig = signingConfigs.findByName("release") ?: signingConfigs.getByName("debug")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}

// Zero dependencies on purpose: nothing to fetch, nothing to leak.
dependencies {}
