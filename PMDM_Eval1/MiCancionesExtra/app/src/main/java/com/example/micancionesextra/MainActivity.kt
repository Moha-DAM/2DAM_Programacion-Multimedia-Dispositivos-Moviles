package com.example.micancionesextra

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
import com.example.micancionesextra.adapter.CancionAdapter
import com.example.micancionesextra.room.MyRoomDatabase
import com.example.micancionesextra.room.entities.Cancion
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
        // EXTRA: cargarCanciones() pasa a onResume (abajo)

        val btnAnadir = findViewById<Button>(R.id.btnAnadir)
        val btnVolver = findViewById<Button>(R.id.btnVolver)

        btnAnadir.setOnClickListener { anadir() }
        btnVolver.setOnClickListener { finish() } // vuelve al Login
    }

    // EXTRA: Ciclo de vida (UD3.1): onResume se ejecuta al abrir la pantalla y también
    // al volver de Editar. Así la lista siempre sale con los cambios
    override fun onResume() {
        super.onResume()
        cargarCanciones()
    }

    // ---------- Lo llama el Adapter ---------------------------------------------------------------------
    // Clic en la fila: abre el enlace en YouTube o en el navegador (Intent implícito, UD3.2)
    fun abrirEnlace(url: String) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        startActivity(intent)
    }

    // EXTRA: icono lápiz: abre Editar y le pasa la canción (Intent explícito, UD3.2)
    fun editar(cancion: Cancion) {
        val intent = Intent(this, EditarActivity::class.java)
        intent.putExtra("id", cancion.id)
        intent.putExtra("titulo", cancion.titulo)
        intent.putExtra("autor", cancion.autor)
        intent.putExtra("url", cancion.url)
        startActivity(intent)
    }

    // EXTRA: icono papelera. ⚠ No está en los temas: AlertDialog antes de borrar
    fun confirmarBorrar(cancion: Cancion) {
        AlertDialog.Builder(this)
            .setTitle(R.string.borrar_titulo)
            .setMessage(R.string.borrar_mensaje)
            .setPositiveButton(R.string.si) { _, _ -> borrar(cancion) }
            .setNegativeButton(R.string.cancelar, null) // null: solo cierra
            .show()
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

    // Después de cada operación: mensaje y campos vacíos
    private fun terminar(mensaje: Int) {
        Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show()
        etTitulo.setText("")
        etAutor.setText("")
        etUrl.setText("")
    }

}