package com.example.ud42_room_cancionesfavoritas.room

import com.example.ud42_room_cancionesfavoritas.room.entities.Cancion

// Precarga: mete canciones solo si la tabla está vacía
// Se llama dentro de lifecycleScope.launch(Dispatchers.IO)
object DatosIniciales {
    fun cargarSiVacia(db: MyRoomDatabase) {
        val dao = db.getCancionDao()
        if (dao.getAll().isEmpty()) {
            dao.insertAll(
                Cancion(0, "MAMA", "KILOS", "https://www.youtube.com/watch?v=y-PunPSZoWU"),
                Cancion(0, "TATA", "TILOS", "https://www.youtube.com/watch?v=y-PunPSZoWU"),
                Cancion(0, "LALA", "LILOS", "https://www.youtube.com/watch?v=y-PunPSZoWU")
            )
        }
    }
}
