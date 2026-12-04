package es.elorrieta.vetapp.bd

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import es.elorrieta.vetapp.bd.dao.MascotaDao
import es.elorrieta.vetapp.bd.dao.VeterinarioDao
import es.elorrieta.vetapp.bd.entidades.Mascota11
import es.elorrieta.vetapp.bd.entidades.Veterinario

// @Database: une las entidades (tablas) con sus DAO.
// version = 1: si cambias una entidad, desinstala la App del emulador.
@Database(entities = [Veterinario::class, Mascota11::class], version = 1, exportSchema = false)
abstract class VetDatabase : RoomDatabase() {

    // Patrón Singleton (UD4.2): solo hay UNA instancia de la base de datos en toda la App
    companion object {
        @Volatile
        private var instance: VetDatabase? = null
        private val LOCK = Any()

        // Se usa así desde cualquier pantalla (Activity): val db = VetDatabase(this)
        operator fun invoke(context: Context) = instance ?: synchronized(LOCK) {
            instance ?: buildDatabase(context).also { instance = it }
        }

        private fun buildDatabase(context: Context) = Room.databaseBuilder(
            context.applicationContext,
            VetDatabase::class.java,
            "vetDataBase"
        ).build()
    }

    // Un método abstracto por cada DAO
    abstract fun getVeterinarioDao(): VeterinarioDao
    abstract fun getMascotaDao(): MascotaDao
}
