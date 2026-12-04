package es.elorrieta.academiaapp

import android.app.Activity
import android.content.Context
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import es.elorrieta.academiaapp.adapters.LeccionAdapter
import es.elorrieta.academiaapp.bd.AcademiaDatabase
import es.elorrieta.academiaapp.bd.entidades.Leccion
import es.elorrieta.academiaapp.bd.entidades.LeccionCompletada
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

// Pantalla 3 - Lecciones de un curso. Se abre desde Cursos con un Intent que lleva el id del curso
class LeccionesActivity : AppCompatActivity() {

    private lateinit var db: AcademiaDatabase
    private lateinit var adapter: LeccionAdapter
    private lateinit var txtSinLecciones: TextView
    private lateinit var txtTitulo: TextView
    private lateinit var txtAlumno: TextView

    private var alumnoId: Long = -1L
    private var cursoId: Long = -1L
    private var lecciones = listOf<Leccion>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_lecciones)

        // Código de la plantilla: deja espacio para que nada quede debajo de las barras del sistema
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        db = AcademiaDatabase(this)

        // Intent (UD3.2): recogemos el id del curso que nos ha enviado CursosActivity con putExtra.
        // "intent" es el Intent que abrió esta Activity; -1 si no llega nada
        cursoId = intent.getLongExtra("cursoId", -1L)

        // Alumno de la sesión
        val prefs = getSharedPreferences("academia_prefs", Context.MODE_PRIVATE)
        alumnoId = prefs.getLong("alumnoId", -1L)

        // Controles
        txtSinLecciones = findViewById(R.id.txtSinLecciones)
        txtTitulo = findViewById(R.id.txtTituloCabecera)
        txtAlumno = findViewById(R.id.txtAlumnoCabecera)
        val recycler = findViewById<RecyclerView>(R.id.recyclerLecciones)
        val btnVolver = findViewById<Button>(R.id.btnVolver)

        // RecyclerView + Adapter: al pulsar una lección, la marcamos o desmarcamos
        adapter = LeccionAdapter(listOf(), listOf()) { leccion ->
            pulsarLeccion(leccion)
        }
        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = adapter

        // Volver: finish() cierra esta pantalla y se vuelve a Cursos
        btnVolver.setOnClickListener {
            finish()
        }

        cargarDatos()
    }

    // Lee de ROOM el curso (para el título), sus lecciones, las completadas y el alumno
    private fun cargarDatos() {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val curso = db.getCursoDao().getById(cursoId)
                val listaLecciones = db.getLeccionDao().getByCurso(cursoId)
                val idsCompletadas = db.getLeccionCompletadaDao().getIdsCompletadas(alumnoId)
                val alumno = db.getAlumnoDao().getById(alumnoId)

                launch(Dispatchers.Main) {
                    // Control de null: puede que el curso no exista
                    if (curso == null) {
                        Toast.makeText(this@LeccionesActivity, R.string.error_curso, Toast.LENGTH_SHORT).show()
                    } else {
                        // Cabecera: nombre de la pantalla + nombre del curso
                        txtTitulo.text = getString(R.string.titulo_lecciones, curso.nombre)
                    }
                    if (alumno != null) {
                        txtAlumno.text = getString(R.string.cabecera_alumno, alumno.nombre, alumno.nivel)
                    }

                    lecciones = listaLecciones
                    adapter.actualizarLista(listaLecciones, idsCompletadas)

                    // Mensaje de error si el curso no tiene lecciones
                    if (listaLecciones.isEmpty()) {
                        txtSinLecciones.visibility = View.VISIBLE
                    } else {
                        txtSinLecciones.visibility = View.GONE
                    }
                }
            } catch (e: Exception) {
                launch(Dispatchers.Main) {
                    Toast.makeText(this@LeccionesActivity, R.string.error_bd, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    // Al pulsar una lección:
    //  - si estaba PENDIENTE  -> se completa ella y TODAS las anteriores
    //  - si estaba COMPLETADA -> se desmarca ella y TODAS las siguientes
    private fun pulsarLeccion(pulsada: Leccion) {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val dao = db.getLeccionCompletadaDao()
                val estabaCompletada = dao.buscar(alumnoId, pulsada.id) != null

                for (leccion in lecciones) {
                    // Fila de esta lección en t_lecciones_completadas (null si no está completada)
                    val fila = dao.buscar(alumnoId, leccion.id)

                    if (!estabaCompletada) {
                        // COMPLETAR: esta y las anteriores (orden menor o igual)
                        if (leccion.orden <= pulsada.orden && fila == null) {
                            dao.insert(LeccionCompletada(alumnoId = alumnoId, leccionId = leccion.id))
                        }
                    } else {
                        // DESMARCAR: esta y las siguientes (orden mayor o igual)
                        if (leccion.orden >= pulsada.orden && fila != null) {
                            dao.delete(fila)
                        }
                    }
                }

                // Después de cada cambio revisamos el nivel del alumno
                recalcularNivel()

                // Retorno de resultados (UD3.2): avisamos a Cursos de que ha habido cambios.
                // Al volver (botón Volver o "atrás" del móvil) recibirá RESULT_OK y recargará el %
                launch(Dispatchers.Main) {
                    setResult(Activity.RESULT_OK)
                }

                // Volvemos a leer todo: la lista y la cabecera cambian al momento
                cargarDatos()
            } catch (e: Exception) {
                launch(Dispatchers.Main) {
                    Toast.makeText(this@LeccionesActivity, R.string.error_bd, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    // Nivel del alumno = nivel MÁS ALTO de los cursos que tiene completados (0 si ninguno).
    // Un curso está completado si tiene lecciones y el alumno las ha hecho todas.
    // OJO: se llama desde dentro de la corrutina con Dispatchers.IO
    private fun recalcularNivel() {
        val cursos = db.getCursoDao().getAll()
        var nivelNuevo = 0
        for (curso in cursos) {
            val total = db.getLeccionDao().contarDeCurso(curso.id)
            val hechas = db.getLeccionCompletadaDao().contarDeCurso(alumnoId, curso.id)
            // Un curso sin lecciones (total = 0) nunca cuenta como completado
            if (total > 0 && hechas == total && curso.nivel > nivelNuevo) {
                nivelNuevo = curso.nivel
            }
        }

        // Solo guardamos en ROOM si el nivel ha cambiado
        val alumno = db.getAlumnoDao().getById(alumnoId)
        if (alumno != null && alumno.nivel != nivelNuevo) {
            alumno.nivel = nivelNuevo
            db.getAlumnoDao().update(alumno)
        }
    }
}
