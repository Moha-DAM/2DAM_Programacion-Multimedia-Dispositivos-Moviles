package es.elorrieta.eval1_pmdm_mohammedaouragh.bd

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import es.elorrieta.eval1_pmdm_mohammedaouragh.bd.dao.CompletadoDao
import es.elorrieta.eval1_pmdm_mohammedaouragh.bd.dao.ElementoDao
import es.elorrieta.eval1_pmdm_mohammedaouragh.bd.dao.UsuarioDao
import es.elorrieta.eval1_pmdm_mohammedaouragh.bd.entidades.Completado
import es.elorrieta.eval1_pmdm_mohammedaouragh.bd.entidades.Elemento
import es.elorrieta.eval1_pmdm_mohammedaouragh.bd.entidades.Usuario

// @Database (UD4.2): une las entidades (tablas) con sus DAO.
// version = 1: si cambias una entidad, desinstala la App del emulador.
// exportSchema = false: quita un aviso amarillo de ROOM al compilar (no es obligatorio)
@Database(entities = [Usuario::class, Elemento::class, Completado::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    // Patrón Singleton (UD4.2): solo hay UNA instancia de la base de datos en toda la App
    companion object {
        @Volatile
        private var instance: AppDatabase? = null
        private val LOCK = Any()

        // Se usa así desde cualquier pantalla (Activity): val db = AppDatabase(this)
        operator fun invoke(context: Context) = instance ?: synchronized(LOCK) {
            instance ?: buildDatabase(context).also { instance = it }
        }

        private fun buildDatabase(context: Context) = Room.databaseBuilder(
            context.applicationContext,
            AppDatabase::class.java,
            "appDataBase"
        ).build()
    }

    // Un método abstracto por cada DAO
    abstract fun getUsuarioDao(): UsuarioDao
    abstract fun getElementoDao(): ElementoDao
    abstract fun getCompletadoDao(): CompletadoDao
}
