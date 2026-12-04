package es.elorrieta.vetapp.bd

import es.elorrieta.vetapp.bd.entidades.Mascota11
import es.elorrieta.vetapp.bd.entidades.Veterinario

// Datos de prueba (UD4.2): si una tabla está vacía, se rellena.
// IMPORTANTE: llamar siempre dentro de una corrutina con Dispatchers.IO
object DatosIniciales {

    fun cargarSiVacia(db: VetDatabase) {
        // Veterinarios: los usuarios que pueden entrar en la App (Login)
        val veterinarioDao = db.getVeterinarioDao()
        if (veterinarioDao.getAll().isEmpty()) {
            veterinarioDao.insertAll(
                Veterinario(login = "vet", pass = "1234", nombre = "Leire"),
                Veterinario(login = "mikel", pass = "1234", nombre = "Mikel")
            )
        }

        // Mascotas
        val dao = db.getMascotaDao()
        if (dao.getAll().isEmpty()) {
            dao.insertAll(
                Mascota11(nombre = "Luna", especie = "Perro", edad = 3, dueno = "Ane Etxeberria", telefono = "600111222"),
                // Sin teléfono: el botón "Llamar al dueño" no debe verse
                Mascota11(nombre = "Michi", especie = "Gato", edad = 5, dueno = "Jon Pérez"),
                Mascota11(nombre = "Toby", especie = "Perro", edad = 1, dueno = "Maite Gómez", telefono = "600333444",
                    observaciones = "Alérgico al pollo"),
                Mascota11(nombre = "Kiwi", especie = "Pájaro", edad = 2, dueno = "Iker Zubiri")
            )
        }
    }
}
