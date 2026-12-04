package es.elorrieta.academiaapp.bd.entidades

import androidx.room.Entity
import androidx.room.PrimaryKey

// @Entity: tabla de cursos (t_cursos)
@Entity(tableName = "t_cursos")
data class Curso(
    @PrimaryKey(autoGenerate = true)
    var id: Long = 0,
    var nombre: String,
    var categoria: String,       // por ejemplo: Programación, Idiomas, Diseño
    var nivel: Int,              // 1, 2 o 3
    var video: String? = null    // URL de YouTube. NO es obligatoria (puede ser null)
)
