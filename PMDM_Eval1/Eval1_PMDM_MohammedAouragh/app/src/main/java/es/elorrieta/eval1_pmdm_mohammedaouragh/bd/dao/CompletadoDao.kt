package es.elorrieta.eval1_pmdm_mohammedaouragh.bd.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import es.elorrieta.eval1_pmdm_mohammedaouragh.bd.entidades.Completado

// @Dao (UD4.2): marcar y desmarcar los elementos completados de cada usuario
@Dao
interface CompletadoDao {

    // Marcar: añade la fila "el usuario X ha completado el elemento Y"
    @Insert
    fun insert(completado: Completado)

    // Desmarcar: borra esa fila
    @Delete
    fun delete(completado: Completado)

    // ¿Tiene este usuario completado este elemento? Devuelve la fila, o null si no
    @Query("SELECT * FROM t_completados WHERE usuarioId = :usuarioId AND elementoId = :elementoId")
    fun buscar(usuarioId: Long, elementoId: Long): Completado?

    // Los ids de los elementos que ha completado el usuario (para marcar los CheckBox de la lista)
    @Query("SELECT elementoId FROM t_completados WHERE usuarioId = :usuarioId")
    fun getIdsCompletados(usuarioId: Long): List<Long>
}
