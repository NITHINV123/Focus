plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.nithin.focus"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.nithin.focus"
        minSdk = 26
        targetSdk = 34
        // GitHub sets the run number, so each new APK installs over the old one.
        versionCode = (System.getenv("GITHUB_RUN_NUMBER") ?: "1").toInt()
        versionName = "1.0.$versionCode"
    }

    signingConfigs {
        // A fixed key keeps the signature the same on every build.
        // Without it, Android refuses to install an update over the old app.
        getByName("debug") {
            storeFile = file("focus-personal.jks")
            storePassword = "focus-personal"
            keyAlias = "focus"
            keyPassword = "focus-personal"
        }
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
    testImplementation("junit:junit:4.13.2")
}
