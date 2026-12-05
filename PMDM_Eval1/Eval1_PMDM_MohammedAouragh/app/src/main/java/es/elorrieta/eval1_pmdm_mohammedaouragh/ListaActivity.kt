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

    // Todos los elementos de ROOM (el filtro trabaja sobre esta lista)
    private var todosLosElementos = listOf<Elemento>()

    // El usuario que ha entrado (llega del Login) y los ids de los elementos que tiene completados
    private var usuarioId: Long = 0L
    private var idsCompletados = listOf<Long>()

    // Retorno de resultados (UD3.2). La Ficha devuelve:
    // - RESULT_OK + un dato (el mensaje) cuando guarda o elimina -> lo enseñamos y recargamos la lista
    // - RESULT_CANCELED cuando se vuelve sin guardar -> no hay nada que recargar
    // Se registra como propiedad de la clase, fuera del clic (igual que en el tema)
    private val fichaLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { resultado ->
        if (resultado.resultCode == Activity.RESULT_OK) {
            // El dato que nos envía la Ficha con putExtra viene en resultado.data
            val mensaje = resultado.data?.getStringExtra("mensaje")
            if (mensaje != null) {
                Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show()
            }
            cargarElementos()
        } else {
            // RESULT_CANCELED: el usuario ha vuelto sin guardar ni eliminar
            Toast.makeText(this, R.string.sin_cambios, Toast.LENGTH_SHORT).show()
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

        // Intent (UD3.2): el nombre y el id que nos envía el Login con putExtra
        val nombreUsuario = intent.getStringExtra("nombreUsuario") ?: ""
        usuarioId = intent.getLongExtra("usuarioId", 0L)
        val txtHola = findViewById<TextView>(R.id.txtHola)
        txtHola.text = getString(R.string.hola_usuario, nombreUsuario)

        spinnerCategorias = findViewById(R.id.spinnerCategorias)
        txtSinElementos = findViewById(R.id.txtSinElementos)
        val recycler = findViewById<RecyclerView>(R.id.recyclerElementos)
        val btnAnadir = findViewById<Button>(R.id.btnAnadir)
        val btnAjustes = findViewById<Button>(R.id.btnAjustes)
        val btnVolver = findViewById<Button>(R.id.btnVolver)

        // RecyclerView + Adapter (UD2.4).
        // Al pulsar un elemento abrimos su Ficha; al pulsar su CheckBox lo completamos o desmarcamos
        adapter = ElementoAdapter(
            listOf(),
            listOf(),
            alPulsarElemento = { elemento -> abrirFicha(elemento.id) },
            alMarcarElemento = { elemento, marcado -> marcarCompletado(elemento, marcado) }
        )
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

        // Añadir: abrimos la Ficha con id 0 (0 = elemento nuevo)
        btnAnadir.setOnClickListener {
            abrirFicha(0L)
        }

        // Ajustes no devuelve ningún resultado: basta con startActivity.
        // Al cambiar el tema o el idioma, Android recrea también esta pantalla
        btnAjustes.setOnClickListener {
            val intent = Intent(this, AjustesActivity::class.java)
            startActivity(intent)
        }

        // Volver: finish() cierra la lista y se ve otra vez el Login (como cerrar sesión)
        btnVolver.setOnClickListener {
            finish()
        }

        cargarElementos()
    }

    // Intent explícito (UD3.2): abre la Ficha y le pasa el id del elemento con putExtra.
    // Usamos el launcher (y no startActivity) porque esperamos su respuesta
    private fun abrirFicha(elementoId: Long) {
        val intent = Intent(this, FichaActivity::class.java)
        intent.putExtra("elementoId", elementoId)
        fichaLauncher.launch(intent)
    }

    // READ: lee todos los elementos de ROOM y los que ha completado este usuario
    private fun cargarElementos() {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val lista = db.getElementoDao().getAll()
                val completados = db.getCompletadoDao().getIdsCompletados(usuarioId)

                // Volvemos al hilo principal para tocar la pantalla
                launch(Dispatchers.Main) {
                    todosLosElementos = lista
                    idsCompletados = completados
                    cargarSpinner()
                    filtrar()
                }
            } catch (e: Exception) {
                launch(Dispatchers.Main) {
                    Toast.makeText(this@ListaActivity, R.string.error_bd, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    // Rellena el Spinner con "Todas" + las categorías que hay en ROOM (sin repetir)
    private fun cargarSpinner() {
        // Guardamos la categoría elegida para volver a marcarla después de recargar
        val elegida = spinnerCategorias.selectedItem?.toString()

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

        val posicion = categorias.indexOf(elegida)
        if (posicion > 0) {
            spinnerCategorias.setSelection(posicion)
        }
    }

    // Muestra solo los elementos de la categoría elegida (posición 0 = "Todas")
    private fun filtrar() {
        val posicion = spinnerCategorias.selectedItemPosition
        val listaFiltrada = mutableListOf<Elemento>()
        for (elemento in todosLosElementos) {
            if (posicion <= 0 || elemento.categoria == spinnerCategorias.selectedItem.toString()) {
                listaFiltrada.add(elemento)
            }
        }
        adapter.actualizarLista(listaFiltrada, idsCompletados)

        // Mensaje de error si no hay elementos que mostrar
        if (listaFiltrada.isEmpty()) {
            txtSinElementos.visibility = View.VISIBLE
        } else {
            txtSinElementos.visibility = View.GONE
        }
    }

    // COMPLETAR / DESMARCAR (tabla t_completados): cada usuario tiene los suyos.
    // Completar = insertar la fila (usuarioId, elementoId). Desmarcar = borrarla
    private fun marcarCompletado(elemento: Elemento, marcado: Boolean) {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val dao = db.getCompletadoDao()
                val fila = dao.buscar(usuarioId, elemento.id)   // null si no estaba completado

                if (marcado && fila == null) {
                    dao.insert(Completado(usuarioId = usuarioId, elementoId = elemento.id))
                } else if (!marcado && fila != null) {
                    dao.delete(fila)
                }

                // Volvemos a leer los completados y repintamos la lista
                val completados = dao.getIdsCompletados(usuarioId)
                launch(Dispatchers.Main) {
                    idsCompletados = completados
                    filtrar()
                }
            } catch (e: Exception) {
                launch(Dispatchers.Main) {
                    Toast.makeText(this@ListaActivity, R.string.error_bd, Toast.LENGTH_SHORT).show()
                    // Repintamos con los datos de antes: el CheckBox vuelve a su estado real
                    filtrar()
                }
            }
        }
    }
}
