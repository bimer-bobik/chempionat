plugins {
    alias(libs.plugins.android.library)
}

group = "com.fnch.netlib"
version = "1.0.0"

android {
    namespace = "com.fnch.netlib"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        minSdk = 34
        consumerProguardFiles("consumer-rules.pro")
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    api(libs.okhttp)
    api(libs.gson)
    testImplementation(libs.junit)
    testImplementation(libs.mockwebserver)
}
