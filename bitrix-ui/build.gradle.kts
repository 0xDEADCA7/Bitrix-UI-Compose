plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.compose)
}

// Other builds find the library by this name through includeBuild.
group = "bitrix.ui"

android {
    namespace = "bitrix.ui"
    compileSdk {
        version = release(37) { minorApiLevel = 1 }
    }
    // Variable font weight works since Android 8.
    defaultConfig { minSdk = 26 }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    testOptions.unitTests.isIncludeAndroidResources = true
}

dependencies {
    api(platform(libs.compose.bom))
    api(libs.compose.foundation)
    testImplementation(libs.compose.test)
    testImplementation(libs.robolectric)
    debugImplementation(libs.compose.test.manifest)
}
