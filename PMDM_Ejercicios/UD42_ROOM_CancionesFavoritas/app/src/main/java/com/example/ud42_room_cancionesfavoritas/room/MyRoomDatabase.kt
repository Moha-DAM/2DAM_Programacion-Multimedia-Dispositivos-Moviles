package com.example.ud42_room_cancionesfavoritas.room

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.ud42_room_cancionesfavoritas.room.dao.CancionDao
import com.example.ud42_room_cancionesfavoritas.room.entities.Cancion

// DATABASE: une las Entities y los DAO
@Database(entities = [Cancion::class], version = 1)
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
}
