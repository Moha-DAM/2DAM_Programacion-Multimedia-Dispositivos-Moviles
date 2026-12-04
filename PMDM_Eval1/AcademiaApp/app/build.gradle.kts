// Gradle del MÓDULO app: aquí se activan los plugins y se añaden las librerías
plugins {
    // Plugin de Android para crear una aplicación
    alias(libs.plugins.android.application)
    // kapt: lee las anotaciones de ROOM y genera el código de la base de datos (UD4.2)
    alias(libs.plugins.legacy.kapt)
}

android {
    namespace = "es.elorrieta.academiaapp"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "es.elorrieta.academiaapp"
        minSdk = 24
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
    // Librerías básicas de la plantilla
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.constraintlayout)

    // RecyclerView (UD2.4)
    implementation(libs.androidx.recyclerview)

    // ROOM (UD4.2)
    implementation(libs.androidx.room.runtime)   // la base de datos
    implementation(libs.androidx.room.ktx)       // soporte de corrutinas
    kapt(libs.androidx.room.compiler)            // procesador de anotaciones (solo al compilar)

    // Pruebas (las añade la plantilla)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}
