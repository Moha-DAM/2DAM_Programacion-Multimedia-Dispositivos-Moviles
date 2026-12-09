package com.example.micancionesextra2.room

import com.example.micancionesextra2.room.entities.Cancion
import com.example.micancionesextra2.room.entities.Usuario

// Precarga: mete datos de prueba solo si la tabla está vacía
// Se llama dentro de lifecycleScope.launch(Dispatchers.IO)
object DatosIniciales {
    fun cargarSiVacia(db: MyRoomDatabase) {
// Un usuario para poder entrar sin registrarse
        val usuarioDao = db.getUsuarioDao()
        if (usuarioDao.getAll().isEmpty()) {
            usuarioDao.insert(Usuario(nombre = "Mohammed", login = "med", pass = "1234"))
        }
// Canciones (las mismas para todos los usuarios)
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