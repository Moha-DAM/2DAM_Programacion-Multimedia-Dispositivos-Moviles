package es.elorrieta.vetapp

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
import es.elorrieta.vetapp.adapters.MascotaAdapter
import es.elorrieta.vetapp.bd.VetDatabase
import es.elorrieta.vetapp.bd.entidades.Mascota11
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

// Pantalla 2 - Lista de mascotas. Se abre desde el Login con un Intent explícito (UD3.2)
class MascotasActivity : AppCompatActivity() {

    private lateinit var db: VetDatabase
    private lateinit var adapter: MascotaAdapter
    private lateinit var spinnerEspecies: Spinner
    private lateinit var txtSinMascotas: TextView

    // Todas las mascotas de ROOM (el filtro trabaja sobre esta lista)
    private var todasLasMascotas = listOf<Mascota11>()

    // Retorno de resultados (UD3.2). La Ficha devuelve RESULT_OK cuando guarda o elimina:
    // entonces recargamos la lista para ver el cambio al momento.
    // Se registra como propiedad de la clase, fuera del clic (igual que en el tema)
    private val fichaLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { resultado ->
        if (resultado.resultCode == Activity.RESULT_OK) {
            cargarMascotas()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_mascotas)

        // Código de la plantilla: deja espacio para que nada quede debajo de las barras del sistema
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        db = VetDatabase(this)

        spinnerEspecies = findViewById(R.id.spinnerEspecies)
        txtSinMascotas = findViewById(R.id.txtSinMascotas)
        val recycler = findViewById<RecyclerView>(R.id.recyclerMascotas)
        val btnAnadir = findViewById<Button>(R.id.btnAnadir)
        val btnAjustes = findViewById<Button>(R.id.btnAjustes)
        val btnVolver = findViewById<Button>(R.id.btnVolver)

        // RecyclerView + Adapter (UD2.4). Al pulsar una mascota abrimos su Ficha
        adapter = MascotaAdapter(listOf()) { mascota ->
            abrirFicha(mascota.id)
        }
        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = adapter

        // Filtro: cada vez que se elige una especie, volvemos a filtrar la lista
        spinnerEspecies.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, v: View?, position: Int, id: Long) {
                filtrar()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
            }
        }

        // Añadir: abrimos la Ficha con id 0 (0 = mascota nueva)
        btnAnadir.setOnClickListener {
            abrirFicha(0L)
        }

        // Ajustes no devuelve ningún resultado: basta con startActivity.
        // Al cambiar el tema o el idioma, Android recrea también esta pantalla
        btnAjustes.setOnClickListener {
            val intent = Intent(this, AjustesActivity::class.java)
            startActivity(intent)
        }

        // Volver: finish() cierra Mascotas y se ve otra vez el Login (como cerrar sesión)
        btnVolver.setOnClickListener {
            finish()
        }

        cargarMascotas()
    }

    // Intent explícito (UD3.2): abre la Ficha y le pasa el id de la mascota con putExtra.
    // Usamos el launcher (y no startActivity) porque esperamos su respuesta
    private fun abrirFicha(mascotaId: Long) {
        val intent = Intent(this, FichaActivity::class.java)
        intent.putExtra("mascotaId", mascotaId)
        fichaLauncher.launch(intent)
    }

    // READ: lee todas las mascotas de ROOM
    private fun cargarMascotas() {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val lista = db.getMascotaDao().getAll()

                // Volvemos al hilo principal para tocar la pantalla
                launch(Dispatchers.Main) {
                    todasLasMascotas = lista
                    cargarSpinner()
                    filtrar()
                }
            } catch (e: Exception) {
                launch(Dispatchers.Main) {
                    Toast.makeText(this@MascotasActivity, R.string.error_bd, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    // Rellena el Spinner con "Todas" + las especies que hay en ROOM (sin repetir)
    private fun cargarSpinner() {
        val especies = mutableListOf<String>()
        especies.add(getString(R.string.todas))
        for (mascota in todasLasMascotas) {
            if (!especies.contains(mascota.especie)) {
                especies.add(mascota.especie)
            }
        }
        val spinnerAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, especies)
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerEspecies.adapter = spinnerAdapter
    }

    // Muestra solo las mascotas de la especie elegida (posición 0 = "Todas")
    private fun filtrar() {
        val posicion = spinnerEspecies.selectedItemPosition
        val listaFiltrada = mutableListOf<Mascota11>()
        for (mascota in todasLasMascotas) {
            if (posicion <= 0 || mascota.especie == spinnerEspecies.selectedItem.toString()) {
                listaFiltrada.add(mascota)
            }
        }
        adapter.actualizarLista(listaFiltrada)

        // Mensaje de error si no hay mascotas que mostrar
        if (listaFiltrada.isEmpty()) {
            txtSinMascotas.visibility = View.VISIBLE
        } else {
            txtSinMascotas.visibility = View.GONE
        }
    }
}
