package com.example.ud42_room_empresas.room

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.ud42_room_empresas.room.dao.EnterpriseDao
import com.example.ud42_room_empresas.room.entities.Enterprise

// Database: une las entidades con sus DAO. Por cada tabla, otra entrada en [ ].
// exportSchema = false: solo quita un aviso amarillo al compilar
@Database(entities = [Enterprise::class], version = 1, exportSchema = false)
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

    // Un método abstracto por cada DAO
    abstract fun getEnterpriseDao(): EnterpriseDao
}
