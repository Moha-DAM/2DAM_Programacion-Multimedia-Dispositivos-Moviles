plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.ud02_2_ejercicio09"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.ud02_1_ejercicio06"
        // AJUSTE Ej. 9: minSdk 26 (Android 8). Con 37 solo se instalaba en Android 17
        // y la tablet (Android 16) daba INSTALL_FAILED_OLDER_SDK.
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.core.ktx)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
}