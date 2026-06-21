plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.marierie.nosplash"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.marierie.nosplash"
        minSdk = 26
        targetSdk = 36
        versionCode = 6
        versionName = "1.5"
    }
}

dependencies {
    compileOnly(libs.xposed.api)
}
