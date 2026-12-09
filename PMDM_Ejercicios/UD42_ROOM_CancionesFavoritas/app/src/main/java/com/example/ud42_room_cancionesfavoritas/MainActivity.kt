package com.example.ud42_room_cancionesfavoritas

import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.ud42_room_cancionesfavoritas.adapter.CancionAdapter
import com.example.ud42_room_cancionesfavoritas.room.DatosIniciales
import com.example.ud42_room_cancionesfavoritas.room.MyRoomDatabase
import com.example.ud42_room_cancionesfavoritas.room.entities.Cancion
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

// Una sola pantalla: lista de canciones (ROOM + RecyclerView) y CRUD
class MainActivity : AppCompatActivity() {

    private lateinit var db: MyRoomDatabase
    private lateinit var adapter: CancionAdapter
    private lateinit var etTitulo: EditText
    private lateinit var etAutor: EditText
    private lateinit var etUrl: EditText
    private var seleccionada: Cancion? = null // la elegida con pulsación larga

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        // Código de la plantilla: deja sitio a las barras del sistema
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        etTitulo = findViewById(R.id.etTitulo)
        etAutor = findViewById(R.id.etAutor)
        etUrl = findViewById(R.id.etUrl)

        // RecyclerView con el adapter vacío: se llena desde ROOM
        val rvCanciones: RecyclerView = findViewById(R.id.rvCanciones)
        rvCanciones.layoutManager = LinearLayoutManager(this)
        adapter = CancionAdapter(mutableListOf())
        rvCanciones.adapter = adapter

        db = MyRoomDatabase(this) // Singleton

        // Precarga y lectura en la MISMA corrutina (así la lista no sale vacía)
        lifecycleScope.launch(Dispatchers.IO) {
            DatosIniciales.cargarSiVacia(db)
            cargarCanciones()
        }

        findViewById<Button>(R.id.btnAnadir).setOnClickListener { anadir() }
        findViewById<Button>(R.id.btnModificar).setOnClickListener { modificar() }
        findViewById<Button>(R.id.btnBorrar).setOnClickListener { confirmarBorrar() }
    }

    // ---------- Lo llama el Adapter ----------

    // Pulsación corta: abre el enlace (Intent implícito, UD3.2)
    fun abrirEnlace(url: String) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        startActivity(intent)
    }

    // Pulsación larga: pone los datos de la canción en los campos
    fun seleccionar(cancion: Cancion) {
        seleccionada = cancion
        etTitulo.setText(cancion.titulo)
        etAutor.setText(cancion.autor)
        etUrl.setText(cancion.url)
    }

    // ---------- CRUD con ROOM ----------

    // READ: lee la tabla en IO y actualiza el adapter en Main
    private fun cargarCanciones() {
        lifecycleScope.launch(Dispatchers.IO) {
            val lista = db.getCancionDao().getAll()
            launch(Dispatchers.Main) {
                adapter.update(lista.toMutableList())
            }
        }
    }

    // CREATE: id 0 = ROOM le da uno nuevo
    private fun anadir() {
        val cancion = leerCampos(0) ?: return
        lifecycleScope.launch(Dispatchers.IO) {
            db.getCancionDao().insertAll(cancion)
            cargarCanciones()
            launch(Dispatchers.Main) { terminar(R.string.cancion_anadida) }
        }
    }

    // UPDATE: con el id de la elegida, ROOM cambia esa fila
    private fun modificar() {
        val elegida = seleccionada
        if (elegida == null) {
            Toast.makeText(this, R.string.elige_cancion, Toast.LENGTH_SHORT).show()
            return
        }
        val cancion = leerCampos(elegida.id) ?: return
        lifecycleScope.launch(Dispatchers.IO) {
            db.getCancionDao().update(cancion)
            cargarCanciones()
            launch(Dispatchers.Main) { terminar(R.string.cancion_modificada) }
        }
    }

    // ⚠️ No está en los temas: AlertDialog antes de borrar
    private fun confirmarBorrar() {
        val elegida = seleccionada
        if (elegida == null) {
            Toast.makeText(this, R.string.elige_cancion, Toast.LENGTH_SHORT).show()
            return
        }
        AlertDialog.Builder(this)
            .setTitle(R.string.borrar_titulo)
            .setMessage(R.string.borrar_mensaje)
            .setPositiveButton(R.string.si) { _, _ -> borrar(elegida) }
            .setNegativeButton(R.string.cancelar, null) // null: solo cierra
            .show()
    }

    // DELETE
    private fun borrar(cancion: Cancion) {
        lifecycleScope.launch(Dispatchers.IO) {
            db.getCancionDao().delete(cancion)
            cargarCanciones()
            launch(Dispatchers.Main) { terminar(R.string.cancion_borrada) }
        }
    }

    // ---------- Ayudas ----------

    // Lee los campos y crea la Cancion. null si falta alguno
    private fun leerCampos(id: Long): Cancion? {
        val titulo = etTitulo.text.toString()
        val autor = etAutor.text.toString()
        val url = etUrl.text.toString()
        if (titulo.isEmpty() || autor.isEmpty() || url.isEmpty()) {
            Toast.makeText(this, R.string.error_campos, Toast.LENGTH_SHORT).show()
            return null
        }
        return Cancion(id, titulo, autor, url)
    }

    // Después de cada operación: mensaje, campos vacíos y nada elegido
    private fun terminar(mensaje: Int) {
        Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show()
        etTitulo.setText("")
        etAutor.setText("")
        etUrl.setText("")
        seleccionada = null
    }
}
