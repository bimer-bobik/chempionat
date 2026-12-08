plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.fnch.hrconnect"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.fnch.hrconnect"
        minSdk = 34
        targetSdk = 37
        versionCode = 1
        versionName = "1.0.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation("com.fnch.uikit:uikit:1.0.0")
    implementation("com.fnch.netlib:netlib:1.0.0")
    implementation(libs.androidx.activity.compose)
    testImplementation(libs.junit)
}
