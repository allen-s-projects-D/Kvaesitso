plugins {
    id("com.android.application")
}

android {
    namespace = "com.example.milauncherplugin"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.example.milauncherplugin"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
    }
}

dependencies {
    implementation("de.mm20.launcher2:plugin-sdk:2.3.0")
}
