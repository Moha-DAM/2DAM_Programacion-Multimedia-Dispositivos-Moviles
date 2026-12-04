package es.elorrieta.academiaapp.bd.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import es.elorrieta.academiaapp.bd.entidades.Alumno

// @Dao: interfaz con las operaciones sobre la tabla t_alumnos.
// Lo que empieza por ":" (:login, :pass...) son los parámetros del método.
@Dao
interface AlumnoDao {

    // Login: devuelve el alumno si login y pass coinciden; si no, null
    @Query("SELECT * FROM t_alumnos WHERE login = :login AND pass = :pass")
    fun login(login: String, pass: String): Alumno?

    // Cabecera y nivel: el alumno que ha iniciado sesión
    @Query("SELECT * FROM t_alumnos WHERE id = :id")
    fun getById(id: Long): Alumno?

    // Datos iniciales: para saber si la tabla está vacía
    @Query("SELECT * FROM t_alumnos")
    fun getAll(): List<Alumno>

    @Insert
    fun insertAll(vararg alumnos: Alumno)

    // Guarda los cambios del alumno (lo usamos para el nivel)
    @Update
    fun update(alumno: Alumno)
}
