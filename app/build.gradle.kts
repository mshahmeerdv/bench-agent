plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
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

    buildTypes {
        release {
            isMinifyEnabled = false
            // Sign with your own keystore; create one with:
            //   keytool -genkeypair -v -keystore bench-agent.jks -alias bench -keyalg RSA -keysize 2048 -validity 10000
            // The QR provisioning checksum must match THIS signed artifact.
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
