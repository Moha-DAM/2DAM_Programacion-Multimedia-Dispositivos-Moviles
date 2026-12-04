package es.elorrieta.vetapp.bd.entidades

import androidx.room.Entity
import androidx.room.PrimaryKey

// @Entity: esta data class es la TABLA t_veterinarios. Cada propiedad es una columna.
// Son los usuarios que pueden entrar en la App (Login).
@Entity(tableName = "t_veterinarios")
data class Veterinario(
    // Clave primaria autoincremental: ROOM le da el valor al insertar
    @PrimaryKey(autoGenerate = true)
    var id: Long = 0,
    var login: String,
    var pass: String,
    var nombre: String
)
