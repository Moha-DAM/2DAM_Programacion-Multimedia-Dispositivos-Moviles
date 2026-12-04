package es.elorrieta.academiaapp.bd.entidades

import androidx.room.Entity
import androidx.room.PrimaryKey

// @Entity: esta data class es una TABLA de la base de datos (t_alumnos).
// Cada propiedad es una columna.
@Entity(tableName = "t_alumnos")
data class Alumno(
    // Clave primaria autoincremental: ROOM le da el valor al insertar
    @PrimaryKey(autoGenerate = true)
    var id: Long = 0,
    var login: String,
    var pass: String,
    var nombre: String,
    var nivel: Int = 0      // empieza en 0: todavía no ha completado ningún curso
)
