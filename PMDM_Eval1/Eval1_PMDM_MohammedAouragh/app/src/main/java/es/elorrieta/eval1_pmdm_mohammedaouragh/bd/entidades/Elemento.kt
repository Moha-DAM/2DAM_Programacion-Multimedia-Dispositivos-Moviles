package es.elorrieta.eval1_pmdm_mohammedaouragh.bd.entidades

import androidx.room.Entity
import androidx.room.PrimaryKey

// @Entity (UD4.2): esta data class es la TABLA t_elementos. Cada propiedad es una columna.
// CAMBIAR en cada proyecto: el nombre de la clase, el de la tabla y las columnas del enunciado.
// Los campos con "?" pueden ser null: son los NO obligatorios
@Entity(tableName = "t_elementos")
data class Elemento(
    // Clave primaria autoincremental: ROOM le da el valor al insertar
    @PrimaryKey(autoGenerate = true)
    var id: Long = 0,
    var nombre: String,
    var categoria: String,          // se usa en el filtro de la lista
    var nivel: Int,                 // un número: 1, 2, 3...
    var telefono: String? = null,   // opcional: botón Llamar (ACTION_DIAL)
    var email: String? = null,      // opcional: botón Enviar email (ACTION_SENDTO)
    var url: String? = null,        // opcional: botón Abrir enlace (ACTION_VIEW): web o vídeo de YouTube
    var foto: ByteArray? = null     // opcional: la foto de la cámara en bytes
)
