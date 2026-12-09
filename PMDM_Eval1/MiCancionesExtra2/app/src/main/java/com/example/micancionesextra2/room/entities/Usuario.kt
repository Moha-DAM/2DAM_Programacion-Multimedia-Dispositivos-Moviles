package com.example.micancionesextra2.room.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

// ENTITY: cada objeto Usuario es una fila de la tabla t_usuarios
@Entity(tableName = "t_usuarios")
data class Usuario(
    @PrimaryKey(autoGenerate = true) // clave primaria autoincremental
    var id: Long = 0, // 0 = ROOM le da el valor al insertar
    var nombre: String,
    var login: String,
    var pass: String
)
