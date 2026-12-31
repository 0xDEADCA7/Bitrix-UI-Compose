plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.compose)
}

// По этому имени библиотеку находит чужая сборка через includeBuild.
group = "bitrix.ui"

android {
    namespace = "bitrix.ui"
    compileSdk {
        version = release(37) { minorApiLevel = 1 }
    }
    // Начиная с Android 8 работает переменная насыщенность шрифта.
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
