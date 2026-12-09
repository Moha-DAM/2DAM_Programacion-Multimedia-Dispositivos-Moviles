package com.example.ud42_room_empresas.room.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.example.ud42_room_empresas.room.entities.Enterprise

// DAO: las operaciones sobre la tabla t_enterprises (un DAO por tabla)
@Dao
interface EnterpriseDao {

    @Query("select * from t_enterprises order by id")
    fun getAll(): List<Enterprise>

    @Insert
    fun insertAll(vararg enterprises: Enterprise)

    // Borra por la clave primaria: el objeto tiene que traer su id
    @Delete
    fun delete(enterprise: Enterprise)

    // Borra con SQL propia: basta el nombre, no hace falta el id
    @Query("delete from t_enterprises where nombre = :name")
    fun deleteByName(name: String)
}
