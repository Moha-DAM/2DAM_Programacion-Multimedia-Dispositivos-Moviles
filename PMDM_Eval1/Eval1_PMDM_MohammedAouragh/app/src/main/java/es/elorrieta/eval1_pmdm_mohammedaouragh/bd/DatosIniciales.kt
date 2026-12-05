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
                // Con teléfono, email y enlace: en la Ficha se ven Llamar, Enviar email y Abrir enlace
                Elemento(nombre = "Yoga", categoria = "Deporte", nivel = 1, telefono = "600111222",
                    email = "yoga@example.com", url = "https://www.youtube.com/results?search_query=yoga"),
                // Sin teléfono, email ni enlace: esos tres botones no deben verse
                Elemento(nombre = "Fútbol", categoria = "Deporte", nivel = 2),
                Elemento(nombre = "Guitarra", categoria = "Música", nivel = 1,
                    url = "https://www.youtube.com/results?search_query=guitarra"),
                Elemento(nombre = "Piano", categoria = "Música", nivel = 3, telefono = "600333444",
                    email = "piano@example.com"),
                Elemento(nombre = "Paella", categoria = "Cocina", nivel = 2)
            )
        }
    }
}
