package es.elorrieta.academiaapp.bd

import es.elorrieta.academiaapp.bd.entidades.Alumno
import es.elorrieta.academiaapp.bd.entidades.Curso
import es.elorrieta.academiaapp.bd.entidades.Leccion

// Datos de prueba (UD4.2): si las tablas están vacías, se rellenan.
// IMPORTANTE: llamar siempre dentro de una corrutina con Dispatchers.IO
object DatosIniciales {

    fun cargarSiVacia(db: AcademiaDatabase) {

        // ---------- ALUMNOS ----------
        val alumnoDao = db.getAlumnoDao()
        if (alumnoDao.getAll().isEmpty()) {
            alumnoDao.insertAll(
                Alumno(login = "ana", pass = "1234", nombre = "Ana"),
                Alumno(login = "jon", pass = "1234", nombre = "Jon")
            )
        }

        // ---------- CURSOS Y LECCIONES ----------
        val cursoDao = db.getCursoDao()
        val leccionDao = db.getLeccionDao()
        if (cursoDao.getAll().isEmpty()) {

            // insert() devuelve el id del curso: lo usamos para crear sus lecciones
            val c1 = cursoDao.insert(
                Curso(
                    nombre = "Kotlin desde cero", categoria = "Programación", nivel = 1,
                    video = "https://www.youtube.com/results?search_query=kotlin+desde+cero"
                )
            )
            leccionDao.insertAll(
                Leccion(cursoId = c1, orden = 1, titulo = "Variables y tipos", duracion = 15),
                Leccion(cursoId = c1, orden = 2, titulo = "Condiciones y bucles", duracion = 20),
                Leccion(cursoId = c1, orden = 3, titulo = "Funciones", duracion = 25)
            )

            // Curso SIN vídeo (el vídeo no es obligatorio)
            val c2 = cursoDao.insert(Curso(nombre = "Inglés básico", categoria = "Idiomas", nivel = 1))
            leccionDao.insertAll(
                Leccion(cursoId = c2, orden = 1, titulo = "Saludos y presentaciones", duracion = 10),
                Leccion(cursoId = c2, orden = 2, titulo = "Los números", duracion = 15),
                Leccion(cursoId = c2, orden = 3, titulo = "En el restaurante", duracion = 20)
            )

            val c3 = cursoDao.insert(
                Curso(
                    nombre = "Bases de datos con ROOM", categoria = "Programación", nivel = 2,
                    video = "https://www.youtube.com/results?search_query=room+android+kotlin"
                )
            )
            leccionDao.insertAll(
                Leccion(cursoId = c3, orden = 1, titulo = "Entidades", duracion = 20),
                Leccion(cursoId = c3, orden = 2, titulo = "DAO y consultas", duracion = 25),
                Leccion(cursoId = c3, orden = 3, titulo = "Corrutinas", duracion = 30)
            )

            val c4 = cursoDao.insert(Curso(nombre = "Diseño de pantallas", categoria = "Diseño", nivel = 2))
            leccionDao.insertAll(
                Leccion(cursoId = c4, orden = 1, titulo = "Layouts", duracion = 15),
                Leccion(cursoId = c4, orden = 2, titulo = "Colores y tipografía", duracion = 20),
                Leccion(cursoId = c4, orden = 3, titulo = "Imágenes", duracion = 15)
            )

            val c5 = cursoDao.insert(
                Curso(
                    nombre = "Inglés para entrevistas", categoria = "Idiomas", nivel = 3,
                    video = "https://www.youtube.com/results?search_query=ingles+entrevista+de+trabajo"
                )
            )
            leccionDao.insertAll(
                Leccion(cursoId = c5, orden = 1, titulo = "Hablar de ti", duracion = 20),
                Leccion(cursoId = c5, orden = 2, titulo = "Tu experiencia", duracion = 25),
                Leccion(cursoId = c5, orden = 3, titulo = "Preguntas difíciles", duracion = 30)
            )

            // Curso SIN lecciones: sirve para probar el mensaje de lista vacía
            cursoDao.insert(Curso(nombre = "Android avanzado", categoria = "Programación", nivel = 3))
        }
    }
}
