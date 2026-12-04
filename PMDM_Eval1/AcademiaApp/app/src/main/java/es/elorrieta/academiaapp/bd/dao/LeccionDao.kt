package es.elorrieta.academiaapp.bd.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import es.elorrieta.academiaapp.bd.entidades.Leccion

// @Dao: operaciones sobre la tabla t_lecciones
@Dao
interface LeccionDao {

    // Lecciones de un curso, en orden (1, 2, 3...)
    @Query("SELECT * FROM t_lecciones WHERE cursoId = :cursoId ORDER BY orden")
    fun getByCurso(cursoId: Long): List<Leccion>

    // Cuántas lecciones tiene un curso (para calcular el %)
    @Query("SELECT COUNT(*) FROM t_lecciones WHERE cursoId = :cursoId")
    fun contarDeCurso(cursoId: Long): Int

    @Insert
    fun insertAll(vararg lecciones: Leccion)
}
