package com.example.ud42_room_cancionesfavoritas.room.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

// ENTITY: cada objeto Cancion es una fila de la tabla t_canciones
@Entity(tableName = "t_canciones")
data class Cancion(
    @PrimaryKey(autoGenerate = true) // clave primaria autoincremental
    var id: Long = 0, // 0 = ROOM le da el valor al insertar
    var titulo: String,
    var autor: String,
    var url: String
)
