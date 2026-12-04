package es.elorrieta.academiaapp

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import es.elorrieta.academiaapp.adapters.CursoAdapter
import es.elorrieta.academiaapp.bd.AcademiaDatabase
import es.elorrieta.academiaapp.bd.entidades.Curso
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

// Pantalla 2 - Cursos. Se abre desde Login con un Intent explícito (UD3.2)
class CursosActivity : AppCompatActivity() {

    private lateinit var db: AcademiaDatabase
    private lateinit var adapter: CursoAdapter
    private lateinit var spinnerCategorias: Spinner
    private lateinit var txtSinCursos: TextView
    private lateinit var txtAlumno: TextView

    private var alumnoId: Long = -1L
    // Todos los cursos de ROOM (el filtro trabaja sobre esta lista)
    private var todosLosCursos = listOf<Curso>()
    // % de cada curso: clave = id del curso, valor = porcentaje
    private var porcentajes = mapOf<Long, Int>()

    // Retorno de resultados (UD3.2). Abrimos Lecciones con este "launcher".
    // Si Lecciones vuelve con RESULT_OK (el alumno ha cambiado algo), recargamos los cursos
    // para que el % y el nivel de la cabecera estén al día.
    // Se registra como propiedad de la clase, fuera del clic (igual que en el tema)
    private val leccionesLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { resultado ->
        if (resultado.resultCode == Activity.RESULT_OK) {
            cargarDatos()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_cursos)

        // Código de la plantilla: deja espacio para que nada quede debajo de las barras del sistema
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        db = AcademiaDatabase(this)

        // Alumno de la sesión (lo guardó el Login en SharedPreferences)
        val prefs = getSharedPreferences("academia_prefs", Context.MODE_PRIVATE)
        alumnoId = prefs.getLong("alumnoId", -1L)

        // Controles
        spinnerCategorias = findViewById(R.id.spinnerCategorias)
        txtSinCursos = findViewById(R.id.txtSinCursos)
        txtAlumno = findViewById(R.id.txtAlumnoCabecera)
        val txtTitulo = findViewById<TextView>(R.id.txtTituloCabecera)
        val recycler = findViewById<RecyclerView>(R.id.recyclerCursos)
        val btnSalir = findViewById<Button>(R.id.btnSalir)

        // Cabecera: nombre de la pantalla
        txtTitulo.text = getString(R.string.titulo_cursos)

        // RecyclerView + Adapter (UD2.4). Al pulsar un curso abrimos Lecciones
        // y le pasamos el id del curso con putExtra (UD3.2)
        adapter = CursoAdapter(listOf(), mapOf()) { curso ->
            val intent = Intent(this, LeccionesActivity::class.java)
            intent.putExtra("cursoId", curso.id)
            leccionesLauncher.launch(intent)
        }
        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = adapter

        // Filtro: cada vez que se elige una categoría, volvemos a filtrar la lista
        spinnerCategorias.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, v: View?, position: Int, id: Long) {
                filtrar()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
            }
        }

        // Salir: finish() cierra esta Activity y se vuelve a la anterior de la pila (Login).
        // No se hace un Intent a Login: eso crearía un Login nuevo encima (lo explica UD3.2)
        btnSalir.setOnClickListener {
            finish()
        }

        cargarDatos()
    }

    // Lee de ROOM el alumno, los cursos y calcula el % de cada curso
    private fun cargarDatos() {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val alumno = db.getAlumnoDao().getById(alumnoId)
                val cursos = db.getCursoDao().getAll()

                // % de cada curso = lecciones completadas * 100 / lecciones del curso
                val mapa = mutableMapOf<Long, Int>()
                for (curso in cursos) {
                    val total = db.getLeccionDao().contarDeCurso(curso.id)
                    val hechas = db.getLeccionCompletadaDao().contarDeCurso(alumnoId, curso.id)
                    if (total == 0) {
                        // Un curso sin lecciones tiene 0 % (no se puede dividir entre 0)
                        mapa[curso.id] = 0
                    } else {
                        mapa[curso.id] = hechas * 100 / total
                    }
                }

                // Volvemos al hilo principal para tocar la pantalla
                launch(Dispatchers.Main) {
                    // Cabecera: nombre y nivel del alumno
                    if (alumno != null) {
                        txtAlumno.text = getString(R.string.cabecera_alumno, alumno.nombre, alumno.nivel)
                    }
                    todosLosCursos = cursos
                    porcentajes = mapa
                    cargarSpinner()
                    filtrar()
                }
            } catch (e: Exception) {
                launch(Dispatchers.Main) {
                    Toast.makeText(this@CursosActivity, R.string.error_bd, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    // Rellena el Spinner con "Todas" + las categorías que hay en ROOM (sin repetir)
    private fun cargarSpinner() {
        val categorias = mutableListOf<String>()
        categorias.add(getString(R.string.todas))
        for (curso in todosLosCursos) {
            if (!categorias.contains(curso.categoria)) {
                categorias.add(curso.categoria)
            }
        }
        val spinnerAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, categorias)
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerCategorias.adapter = spinnerAdapter
    }

    // Muestra solo los cursos de la categoría elegida (posición 0 = "Todas")
    private fun filtrar() {
        val posicion = spinnerCategorias.selectedItemPosition
        val listaFiltrada = mutableListOf<Curso>()
        for (curso in todosLosCursos) {
            if (posicion <= 0 || curso.categoria == spinnerCategorias.selectedItem.toString()) {
                listaFiltrada.add(curso)
            }
        }
        adapter.actualizarLista(listaFiltrada, porcentajes)

        // Mensaje de error si no hay cursos que mostrar
        if (listaFiltrada.isEmpty()) {
            txtSinCursos.visibility = View.VISIBLE
        } else {
            txtSinCursos.visibility = View.GONE
        }
    }
}
