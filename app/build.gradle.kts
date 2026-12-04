plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "vn.beecube.remote"
    compileSdk = 35

    defaultConfig {
        applicationId = "vn.beecube.remote"
        minSdk = 23
        targetSdk = 28
        versionCode = 1
        versionName = "1.0"
    }
}
