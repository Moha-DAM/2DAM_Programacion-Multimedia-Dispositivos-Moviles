package com.example.ud42_room_cancionesfavoritas.room.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.ud42_room_cancionesfavoritas.room.entities.Cancion

// DAO: las operaciones sobre la tabla t_canciones
@Dao
interface CancionDao {

    @Query("SELECT * FROM t_canciones ORDER BY id")
    fun getAll(): List<Cancion>

    @Insert
    fun insertAll(vararg canciones: Cancion) // vararg: una o varias de golpe

    @Update
    fun update(cancion: Cancion) // busca la fila por su id

    @Delete
    fun delete(cancion: Cancion) // busca la fila por su id
}
