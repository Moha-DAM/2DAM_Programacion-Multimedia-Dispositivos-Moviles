package com.example.micancionesextra2.room.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.micancionesextra2.room.entities.Usuario


// DAO: las operaciones sobre la tabla t_usuarios
@Dao
interface UsuarioDao {

    // Login: el usuario si login y pass coinciden; si no, null
    @Query("SELECT * FROM t_usuarios WHERE login = :login AND pass = :pass")
    fun login(login: String, pass: String): Usuario?

    // Un usuario por su id (para la cabecera de la lista)
    @Query("SELECT * FROM t_usuarios WHERE id = :id")
    fun getById(id: Long): Usuario

    // Para saber si la tabla está vacía (precarga)
    @Query("SELECT * FROM t_usuarios")
    fun getAll(): List<Usuario>

    @Insert
    fun insert(usuario: Usuario) // Registro
}