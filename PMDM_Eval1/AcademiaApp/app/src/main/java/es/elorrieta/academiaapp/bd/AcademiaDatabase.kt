package es.elorrieta.academiaapp.bd

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import es.elorrieta.academiaapp.bd.dao.AlumnoDao
import es.elorrieta.academiaapp.bd.dao.CursoDao
import es.elorrieta.academiaapp.bd.dao.LeccionCompletadaDao
import es.elorrieta.academiaapp.bd.dao.LeccionDao
import es.elorrieta.academiaapp.bd.entidades.Alumno
import es.elorrieta.academiaapp.bd.entidades.Curso
import es.elorrieta.academiaapp.bd.entidades.Leccion
import es.elorrieta.academiaapp.bd.entidades.LeccionCompletada

// @Database: une las 4 entidades (tablas) con sus DAO.
// version = 1: si cambias una entidad, desinstala la App del emulador.
@Database(
    entities = [Alumno::class, Curso::class, Leccion::class, LeccionCompletada::class],
    version = 1,
    exportSchema = false
)
abstract class AcademiaDatabase : RoomDatabase() {

    // Patrón Singleton (UD4.2): solo hay UNA instancia de la base de datos en toda la App
    companion object {
        @Volatile
        private var instance: AcademiaDatabase? = null
        private val LOCK = Any()

        // Se usa así desde cualquier pantalla (Activity): val db = AcademiaDatabase(this)
        operator fun invoke(context: Context) = instance ?: synchronized(LOCK) {
            instance ?: buildDatabase(context).also { instance = it }
        }

        private fun buildDatabase(context: Context) = Room.databaseBuilder(
            context.applicationContext,
            AcademiaDatabase::class.java,
            "academiaDataBase"
        ).build()
    }

    // Un método abstracto por cada DAO
    abstract fun getAlumnoDao(): AlumnoDao
    abstract fun getCursoDao(): CursoDao
    abstract fun getLeccionDao(): LeccionDao
    abstract fun getLeccionCompletadaDao(): LeccionCompletadaDao
}
