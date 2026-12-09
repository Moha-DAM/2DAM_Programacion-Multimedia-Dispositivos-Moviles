plugins {
    alias(libs.plugins.android.application)
    // KSP: procesa las anotaciones de ROOM (antes se usaba kapt)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.example.ud42_room_empresas"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.ud42_room_empresas"
        minSdk = 37
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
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

    // ROOM
    implementation(libs.androidx.room.runtime)
    // Procesador de anotaciones: genera el código de ROOM al compilar
    ksp(libs.androidx.room.compiler)
    // Extensiones de Kotlin (corrutinas)
    implementation(libs.androidx.room.ktx)
}