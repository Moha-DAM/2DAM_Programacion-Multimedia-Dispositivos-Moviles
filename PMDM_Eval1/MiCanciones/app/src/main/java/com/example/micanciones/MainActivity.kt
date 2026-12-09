package com.example.micanciones

import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.micanciones.adapter.CancionAdapter
import com.example.micanciones.room.MyRoomDatabase
import com.example.micanciones.room.entities.Cancion
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

// Pantalla 3 - Lista de canciones (ROOM + RecyclerView) y CRUD.
// Llega desde el Login con el id del usuario
class MainActivity : AppCompatActivity() {

    private lateinit var db: MyRoomDatabase
    private lateinit var adapter: CancionAdapter
    private lateinit var etTitulo: EditText
    private lateinit var etAutor: EditText
    private lateinit var etUrl: EditText
    private var seleccionada: Cancion? = null // la elegida al pulsar una fila

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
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

        // La precarga ya la hizo el Login: aquí solo leemos
        cargarUsuario()
        cargarCanciones()

        val btnAnadir = findViewById<Button>(R.id.btnAnadir)
        val btnModificar = findViewById<Button>(R.id.btnModificar)
        val btnBorrar = findViewById<Button>(R.id.btnBorrar)
        val btnVolver = findViewById<Button>(R.id.btnVolver)

        btnAnadir.setOnClickListener { anadir() }
        btnModificar.setOnClickListener { modificar() }
        btnBorrar.setOnClickListener { confirmarBorrar() }
        btnVolver.setOnClickListener { finish() } // vuelve al Login
    }

    // ---------- Lo llama el Adapter ---------------------------------------------------------------------
    // Icono play: abre el enlace en YouTube o en el navegador (Intent implícito, UD3.2)
    fun abrirEnlace(url: String) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        startActivity(intent)
    }

    // Clic en la fila: pone los datos de la canción en los campos (para Modificar o Borrar)
    fun seleccionar(cancion: Cancion) {
        seleccionada = cancion
        etTitulo.setText(cancion.titulo)
        etAutor.setText(cancion.autor)
        etUrl.setText(cancion.url)
    }

    // ---------- CRUD con ROOM ------------------------------------------------------------------------
    // Cabecera: lee el usuario por su id (llega del Login) y pone su nombre
    private fun cargarUsuario() {
        val usuarioId = intent.getLongExtra("usuarioId", 0L)
        lifecycleScope.launch(Dispatchers.IO) {

            val usuario = db.getUsuarioDao().getById(usuarioId)
            launch(Dispatchers.Main) {

                val txtHola = findViewById<TextView>(R.id.txtHola)
                txtHola.text = getString(R.string.hola_usuario, usuario.nombre)
            }
        }
    }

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

    // ⚠ No está en los temas: AlertDialog antes de borrar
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