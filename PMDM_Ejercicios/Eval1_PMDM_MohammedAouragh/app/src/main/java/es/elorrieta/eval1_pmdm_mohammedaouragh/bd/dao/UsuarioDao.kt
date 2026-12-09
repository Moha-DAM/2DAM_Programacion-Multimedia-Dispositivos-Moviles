package es.elorrieta.eval1_pmdm_mohammedaouragh.bd.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import es.elorrieta.eval1_pmdm_mohammedaouragh.bd.entidades.Usuario

// @Dao (UD4.2): operaciones sobre la tabla t_usuarios.
// Lo que empieza por ":" (:login, :pass) son los parámetros del método
@Dao
interface UsuarioDao {

    // Login: devuelve el usuario si login y pass coinciden; si no, null
    @Query("SELECT * FROM t_usuarios WHERE login = :login AND pass = :pass")
    fun login(login: String, pass: String): Usuario?

    // Datos iniciales: para saber si la tabla está vacía
    @Query("SELECT * FROM t_usuarios")
    fun getAll(): List<Usuario>

    @Insert
    fun insertAll(vararg usuarios: Usuario)
}
