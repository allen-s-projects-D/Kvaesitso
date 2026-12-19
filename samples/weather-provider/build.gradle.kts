plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "io.github.allen_s_projects_d.milauncher.samples.weather"
    compileSdk {
        version = release(libs.versions.compileSdk.get().toInt()) {
            minorApiLevel = libs.versions.compileSdkMinor.get().toInt()
        }
    }
    defaultConfig {
        applicationId = "io.github.allen_s_projects_d.milauncher.samples.weather"
        minSdk = libs.versions.minSdk.get().toInt()
        targetSdk = libs.versions.targetSdk.get().toInt()
        versionCode = 1
        versionName = "1.0"
    }
}

dependencies {
    implementation(project(":plugins:sdk"))
}
