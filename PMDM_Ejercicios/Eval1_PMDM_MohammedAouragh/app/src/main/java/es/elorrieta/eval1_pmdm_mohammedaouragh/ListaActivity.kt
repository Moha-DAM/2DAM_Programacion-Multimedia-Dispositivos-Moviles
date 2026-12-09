package es.elorrieta.eval1_pmdm_mohammedaouragh

import android.app.Activity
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
import es.elorrieta.eval1_pmdm_mohammedaouragh.adapters.ElementoAdapter
import es.elorrieta.eval1_pmdm_mohammedaouragh.bd.AppDatabase
import es.elorrieta.eval1_pmdm_mohammedaouragh.bd.entidades.Completado
import es.elorrieta.eval1_pmdm_mohammedaouragh.bd.entidades.Elemento
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

// Pantalla 2 - Lista. Se abre desde el Login con un Intent explícito (UD3.2)
class ListaActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase
    private lateinit var adapter: ElementoAdapter
    private lateinit var spinnerCategorias: Spinner
    private lateinit var txtSinElementos: TextView

    private var todosLosElementos = listOf<Elemento>()   // todos los de ROOM (el filtro parte de aquí)
    private var usuarioId: Long = 0L                     // el usuario que ha entrado (llega del Login)
    private var idsCompletados = listOf<Long>()          // los elementos que tiene completados

    // Retorno de resultados (UD3.2): la Ficha devuelve RESULT_OK + un mensaje al guardar o eliminar.
    // Se registra como propiedad de la clase (igual que en el tema)
    private val fichaLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { resultado ->
        if (resultado.resultCode == Activity.RESULT_OK) {
            val mensaje = resultado.data?.getStringExtra("mensaje")
            Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show()
            cargarElementos()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_lista)

        // Código de la plantilla: deja espacio para que nada quede debajo de las barras del sistema
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        db = AppDatabase(this)

        // Intent (UD3.2): el nombre y el id que envía el Login con putExtra
        val nombreUsuario = intent.getStringExtra("nombreUsuario")
        usuarioId = intent.getLongExtra("usuarioId", 0L)
        val txtHola = findViewById<TextView>(R.id.txtHola)
        txtHola.text = getString(R.string.hola_usuario, nombreUsuario)

        spinnerCategorias = findViewById(R.id.spinnerCategorias)
        txtSinElementos = findViewById(R.id.txtSinElementos)
        val recycler = findViewById<RecyclerView>(R.id.recyclerElementos)
        val btnAnadir = findViewById<Button>(R.id.btnAnadir)
        val btnAjustes = findViewById<Button>(R.id.btnAjustes)
        val btnVolver = findViewById<Button>(R.id.btnVolver)

        // RecyclerView + Adapter (UD2.4): pulsar la fila abre la Ficha; el CheckBox completa o desmarca
        adapter = ElementoAdapter(
            listOf(),
            listOf(),
            alPulsarElemento = { elemento -> abrirFicha(elemento.id) },
            alMarcarElemento = { elemento, marcado -> marcarCompletado(elemento, marcado) }
        )
        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = adapter

        // Filtro: al elegir una categoría, volvemos a filtrar la lista
        spinnerCategorias.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, v: View?, position: Int, id: Long) {
                filtrar()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
            }
        }

        // Añadir: la Ficha con id 0 (0 = elemento nuevo)
        btnAnadir.setOnClickListener { abrirFicha(0L) }

        // Ajustes: no devuelve nada, basta con startActivity
        btnAjustes.setOnClickListener {
            val intent = Intent(this, AjustesActivity::class.java)
            startActivity(intent)
        }

        // Volver: finish() cierra la lista y se ve otra vez el Login
        btnVolver.setOnClickListener { finish() }

        cargarElementos()
    }

    // Intent explícito (UD3.2): abre la Ficha con el id del elemento.
    // Con el launcher (y no startActivity) porque esperamos su respuesta
    private fun abrirFicha(elementoId: Long) {
        val intent = Intent(this, FichaActivity::class.java)
        intent.putExtra("elementoId", elementoId)
        fichaLauncher.launch(intent)
    }

    // READ: los elementos de ROOM y los que ha completado este usuario
    private fun cargarElementos() {
        lifecycleScope.launch(Dispatchers.IO) {
            val lista = db.getElementoDao().getAll()
            val completados = db.getCompletadoDao().getIdsCompletados(usuarioId)

            launch(Dispatchers.Main) {
                todosLosElementos = lista
                idsCompletados = completados
                cargarSpinner()
                filtrar()
            }
        }
    }

    // Rellena el Spinner con "Todas" + las categorías de ROOM (sin repetir)
    private fun cargarSpinner() {
        val categorias = mutableListOf<String>()
        categorias.add(getString(R.string.todas))
        for (elemento in todosLosElementos) {
            if (!categorias.contains(elemento.categoria)) {
                categorias.add(elemento.categoria)
            }
        }
        val spinnerAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, categorias)
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerCategorias.adapter = spinnerAdapter
    }

    // Muestra solo los elementos de la categoría elegida (posición 0 = "Todas")
    private fun filtrar() {
        val categoria = spinnerCategorias.selectedItem.toString()
        val listaFiltrada = mutableListOf<Elemento>()
        for (elemento in todosLosElementos) {
            if (spinnerCategorias.selectedItemPosition == 0 || elemento.categoria == categoria) {
                listaFiltrada.add(elemento)
            }
        }
        adapter.actualizarLista(listaFiltrada, idsCompletados)

        // Mensaje si no hay elementos que mostrar
        if (listaFiltrada.isEmpty()) {
            txtSinElementos.visibility = View.VISIBLE
        } else {
            txtSinElementos.visibility = View.GONE
        }
    }

    // COMPLETAR / DESMARCAR (tabla t_completados): completar = insertar la fila; desmarcar = borrarla
    private fun marcarCompletado(elemento: Elemento, marcado: Boolean) {
        lifecycleScope.launch(Dispatchers.IO) {
            val dao = db.getCompletadoDao()
            if (marcado) {
                dao.insert(Completado(usuarioId = usuarioId, elementoId = elemento.id))
            } else {
                dao.desmarcar(usuarioId, elemento.id)
            }

            // Volvemos a leer los completados y repintamos la lista
            val completados = dao.getIdsCompletados(usuarioId)
            launch(Dispatchers.Main) {
                idsCompletados = completados
                filtrar()
            }
        }
    }
}
