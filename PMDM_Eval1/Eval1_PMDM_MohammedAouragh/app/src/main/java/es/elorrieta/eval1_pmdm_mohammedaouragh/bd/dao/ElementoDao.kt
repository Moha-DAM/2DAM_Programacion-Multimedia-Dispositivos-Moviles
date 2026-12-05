package es.elorrieta.eval1_pmdm_mohammedaouragh.bd.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import es.elorrieta.eval1_pmdm_mohammedaouragh.bd.entidades.Elemento

// @Dao (UD4.2): las 4 operaciones del CRUD sobre la tabla t_elementos
@Dao
interface ElementoDao {

    // READ: todos los elementos, ordenados por nombre
    @Query("SELECT * FROM t_elementos ORDER BY nombre")
    fun getAll(): List<Elemento>

    // READ: un elemento por su id (para la Ficha). null si no existe
    @Query("SELECT * FROM t_elementos WHERE id = :id")
    fun getById(id: Long): Elemento?

    // CREATE: devuelve el id del elemento nuevo
    @Insert
    fun insert(elemento: Elemento): Long

    // Datos iniciales: varios de golpe
    @Insert
    fun insertAll(vararg elementos: Elemento)

    // UPDATE: busca la fila por su id y cambia el resto de columnas
    @Update
    fun update(elemento: Elemento)

    // DELETE: borra la fila con ese id
    @Delete
    fun delete(elemento: Elemento)
}
