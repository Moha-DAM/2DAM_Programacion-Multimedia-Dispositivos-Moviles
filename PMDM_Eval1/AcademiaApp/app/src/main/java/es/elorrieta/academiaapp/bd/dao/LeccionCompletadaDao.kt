package es.elorrieta.academiaapp.bd.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import es.elorrieta.academiaapp.bd.entidades.LeccionCompletada

// @Dao: operaciones sobre t_lecciones_completadas (el progreso de cada alumno)
@Dao
interface LeccionCompletadaDao {

    // Marcar una lección como completada
    @Insert
    fun insert(completada: LeccionCompletada)

    // Desmarcar: borra esa fila
    @Delete
    fun delete(completada: LeccionCompletada)

    // ¿Tiene este alumno completada esta lección? Devuelve la fila, o null si no
    @Query("SELECT * FROM t_lecciones_completadas WHERE alumnoId = :alumnoId AND leccionId = :leccionId")
    fun buscar(alumnoId: Long, leccionId: Long): LeccionCompletada?

    // Ids de todas las lecciones que ha completado el alumno (para pintar el estado)
    @Query("SELECT leccionId FROM t_lecciones_completadas WHERE alumnoId = :alumnoId")
    fun getIdsCompletadas(alumnoId: Long): List<Long>

    // Cuántas lecciones de UN curso ha completado el alumno (para el %).
    // Unimos las dos tablas para saber a qué curso pertenece cada lección.
    @Query(
        "SELECT COUNT(*) FROM t_lecciones_completadas lc " +
                "INNER JOIN t_lecciones l ON l.id = lc.leccionId " +
                "WHERE lc.alumnoId = :alumnoId AND l.cursoId = :cursoId"
    )
    fun contarDeCurso(alumnoId: Long, cursoId: Long): Int
}
