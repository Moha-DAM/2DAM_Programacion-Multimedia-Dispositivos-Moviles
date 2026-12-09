plugins {
    alias(libs.plugins.android.application)

    // Activa el procesador de anotaciones de ROOM (antes kapt; con AGP 9 se usa KSP)
    alias(libs.plugins.ksp)
}

android {
    namespace = "es.elorrieta.eval1_pmdm_mohammedaouragh"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "es.elorrieta.eval1_pmdm_mohammedaouragh"
        minSdk = 24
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
    // Procesador de anotaciones: KSP genera el código de ROOM al compilar
    ksp(libs.androidx.room.compiler)
    // Extensiones de Kotlin (corrutinas)
    implementation(libs.androidx.room.ktx)

    // RecyclerView (UD2.4). Material ya la trae, pero la ponemos para no depender de eso
    implementation(libs.androidx.recyclerview)
}