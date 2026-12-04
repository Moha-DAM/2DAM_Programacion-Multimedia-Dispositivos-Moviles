package es.elorrieta.vetapp.bd.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import es.elorrieta.vetapp.bd.entidades.Mascota11

// @Dao: las 4 operaciones del CRUD sobre la tabla t_mascotas
@Dao
interface MascotaDao {

    // READ: todas las mascotas, ordenadas por nombre
    @Query("SELECT * FROM t_mascotas ORDER BY nombre")
    fun getAll(): List<Mascota11>

    // READ: una mascota por su id (para la Ficha). null si no existe
    @Query("SELECT * FROM t_mascotas WHERE id = :id")
    fun getById(id: Long): Mascota11?

    // CREATE: devuelve el id de la mascota nueva
    @Insert
    fun insert(mascota: Mascota11): Long

    // Datos iniciales: varias de golpe
    @Insert
    fun insertAll(vararg mascotas: Mascota11)

    // UPDATE: busca la fila por su id y cambia el resto de columnas
    @Update
    fun update(mascota: Mascota11)

    // DELETE: borra la fila con ese id
    @Delete
    fun delete(mascota: Mascota11)
}
