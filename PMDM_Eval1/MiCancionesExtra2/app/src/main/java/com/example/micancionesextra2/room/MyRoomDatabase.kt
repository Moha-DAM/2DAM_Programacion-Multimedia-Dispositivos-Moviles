package com.example.micancionesextra2.room

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.micancionesextra2.room.dao.CancionDao
import com.example.micancionesextra2.room.dao.UsuarioDao
import com.example.micancionesextra2.room.entities.Cancion
import com.example.micancionesextra2.room.entities.Usuario

// DATABASE: une las Entities (2 tablas) y los DAO
@Database(entities = [Cancion::class, Usuario::class], version = 1)
abstract class MyRoomDatabase : RoomDatabase() {
    // Singleton: solo UNA instancia de la BBDD en toda la App
    companion object {
        @Volatile
        private var instance: MyRoomDatabase? = null
        private val LOCK = Any()
        operator fun invoke(context: Context) = instance ?: synchronized(LOCK) {
            instance ?: buildDatabase(context).also { instance = it }
        }
        private fun buildDatabase(context: Context) = Room.databaseBuilder(context,
            MyRoomDatabase::class.java,
            "myDataBase")
            .build()
    }
    // Un método por cada DAO
    abstract fun getCancionDao(): CancionDao
    abstract fun getUsuarioDao(): UsuarioDao
}