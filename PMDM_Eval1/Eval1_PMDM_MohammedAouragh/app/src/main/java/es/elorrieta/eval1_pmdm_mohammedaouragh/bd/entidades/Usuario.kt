package es.elorrieta.eval1_pmdm_mohammedaouragh.bd.entidades

import androidx.room.Entity
import androidx.room.PrimaryKey

// @Entity (UD4.2): esta data class es la TABLA t_usuarios. Cada propiedad es una columna.
// Son los usuarios que pueden entrar en la App (Login)
@Entity(tableName = "t_usuarios")
data class Usuario(
    // Clave primaria autoincremental: ROOM le da el valor al insertar
    @PrimaryKey(autoGenerate = true)
    var id: Long = 0,
    var login: String,
    var pass: String,
    var nombre: String
)
