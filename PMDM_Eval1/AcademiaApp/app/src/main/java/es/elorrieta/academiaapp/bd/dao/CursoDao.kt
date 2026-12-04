package es.elorrieta.academiaapp.bd.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import es.elorrieta.academiaapp.bd.entidades.Curso

// @Dao: operaciones sobre la tabla t_cursos
@Dao
interface CursoDao {

    // Todos los cursos, ordenados por nivel y, dentro del mismo nivel, por nombre
    @Query("SELECT * FROM t_cursos ORDER BY nivel, nombre")
    fun getAll(): List<Curso>

    // Un curso por su id (para el título de la pantalla Lecciones)
    @Query("SELECT * FROM t_cursos WHERE id = :id")
    fun getById(id: Long): Curso?

    // Devuelve el id del curso nuevo: lo necesitamos para crear sus lecciones
    @Insert
    fun insert(curso: Curso): Long
}
