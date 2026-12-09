package es.elorrieta.eval1_pmdm_mohammedaouragh.bd

import es.elorrieta.eval1_pmdm_mohammedaouragh.bd.entidades.Elemento
import es.elorrieta.eval1_pmdm_mohammedaouragh.bd.entidades.Usuario

// Datos de prueba (UD4.2): si una tabla está vacía, se rellena.
// IMPORTANTE: llamar siempre dentro de una corrutina con Dispatchers.IO
object DatosIniciales {

    fun cargarSiVacia(db: AppDatabase) {
        // Usuarios: los que pueden entrar en la App (Login)
        val usuarioDao = db.getUsuarioDao()
        if (usuarioDao.getAll().isEmpty()) {
            usuarioDao.insertAll(
                Usuario(login = "ana", pass = "1234", nombre = "Ana"),
                Usuario(login = "jon", pass = "1234", nombre = "Jon")
            )
        }

        // Elementos. CAMBIAR en cada proyecto por los datos del enunciado
        val elementoDao = db.getElementoDao()
        if (elementoDao.getAll().isEmpty()) {
            elementoDao.insertAll(
                // El enlace es obligatorio: todos lo llevan (con https://)
                Elemento(nombre = "Yoga", categoria = "Deporte", nivel = 1,
                    url = "https://www.youtube.com/results?search_query=yoga"),
                Elemento(nombre = "Fútbol", categoria = "Deporte", nivel = 2,
                    url = "https://www.youtube.com/results?search_query=futbol"),
                Elemento(nombre = "Guitarra", categoria = "Música", nivel = 1,
                    url = "https://www.youtube.com/results?search_query=guitarra"),
                Elemento(nombre = "Piano", categoria = "Música", nivel = 3,
                    url = "https://www.youtube.com/results?search_query=piano"),
                Elemento(nombre = "Paella", categoria = "Cocina", nivel = 2,
                    url = "https://www.youtube.com/results?search_query=paella")
            )
        }
    }
}
