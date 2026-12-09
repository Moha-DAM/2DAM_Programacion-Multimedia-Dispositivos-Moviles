package com.example.ud42_room_empresas.room.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

// Entity: esta data class es la tabla t_enterprises
@Entity(tableName = "t_enterprises")
data class Enterprise(
    @PrimaryKey(autoGenerate = true)    // id autoincremental
    var id: Long = 0,
    var nombre: String,
    var localizacion: String
)
