plugins {
    id("com.android.application")
}

android {
    namespace = "com.example.fridademo"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.fridademo"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
    }

    signingConfigs {
        create("stable") {
            storeFile = rootProject.file("keystore/debug.p12")
            storePassword = "android"
            keyAlias = "debug"
            keyPassword = "android"
            storeType = "PKCS12"
        }
    }

    buildTypes {
        getByName("debug") {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("stable")
        }
    }

    packaging {
        jniLibs {
            useLegacyPackaging = true
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
