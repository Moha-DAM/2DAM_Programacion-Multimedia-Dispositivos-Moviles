// Archivo de Gradle del PROYECTO.
// Aquí solo se DECLARAN los plugins (con "apply false").
// Cada módulo (en nuestro caso, :app) los ACTIVA en su propio build.gradle.kts.
plugins {
    // Plugin de Android para crear una aplicación
    alias(libs.plugins.android.application) apply false

    // kapt: procesa las anotaciones de ROOM (@Entity, @Dao, @Database)
    // En AGP 9 sustituye al antiguo "kotlin-kapt" del tema UD4.2
    alias(libs.plugins.legacy.kapt) apply false
}