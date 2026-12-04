package es.elorrieta.vetapp.bd.entidades

import androidx.room.Entity
import androidx.room.PrimaryKey

// @Entity: esta data class es la TABLA t_mascotas. Cada propiedad es una columna.
// Los campos con "?" pueden ser null: son los NO obligatorios.
@Entity(tableName = "t_mascotas")
data class Mascota11(
    // Clave primaria autoincremental: ROOM le da el valor al insertar
    @PrimaryKey(autoGenerate = true)
    var id: Long = 0,
    var nombre: String,
    var especie: String,                // por ejemplo: Perro, Gato, Pájaro
    var edad: Int,                      // en años
    var dueno: String,
    var telefono: String? = null,       // opcional
    var observaciones: String? = null,  // opcional
    var foto: ByteArray? = null         // opcional: la foto de la cámara en bytes
)
