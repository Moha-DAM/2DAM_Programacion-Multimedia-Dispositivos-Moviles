package es.elorrieta.vetapp.bd.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import es.elorrieta.vetapp.bd.entidades.Veterinario

// @Dao: operaciones sobre la tabla t_veterinarios.
// Lo que empieza por ":" (:login, :pass) son los parámetros del método.
@Dao
interface VeterinarioDao {

    // Login: devuelve el veterinario si login y pass coinciden; si no, null
    @Query("SELECT * FROM t_veterinarios WHERE login = :login AND pass = :pass")
    fun login(login: String, pass: String): Veterinario?

    // Datos iniciales: para saber si la tabla está vacía
    @Query("SELECT * FROM t_veterinarios")
    fun getAll(): List<Veterinario>

    @Insert
    fun insertAll(vararg veterinarios: Veterinario)
}
