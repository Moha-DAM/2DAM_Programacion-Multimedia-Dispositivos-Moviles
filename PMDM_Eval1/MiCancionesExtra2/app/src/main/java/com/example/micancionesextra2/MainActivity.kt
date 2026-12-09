package com.example.micancionesextra2

import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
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
import com.example.micancionesextra2.adapter.CancionAdapter
import com.example.micancionesextra2.room.MyRoomDatabase
import com.example.micancionesextra2.room.entities.Cancion
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

// Pantalla 3 - Lista de canciones (ROOM + RecyclerView) y CRUD.
// Llega desde el Login con el id del usuario
class MainActivity : AppCompatActivity() {

    private lateinit var db: MyRoomDatabase
    private lateinit var adapter: CancionAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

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
    // al volver del Formulario. Así la lista siempre sale con los cambios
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

    // EXTRA: icono lápiz: abre el Formulario y le pasa la canción (Intent explícito, UD3.2)
    fun editar(cancion: Cancion) {
        val intent = Intent(this, FormularioActivity::class.java)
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

    // EXTRA2: botón Añadir: abre el Formulario vacío (sin putExtra: el id será 0)
    private fun anadir() {
        val intent = Intent(this, FormularioActivity::class.java)
        startActivity(intent)
    }

    // DELETE
    private fun borrar(cancion: Cancion) {
        lifecycleScope.launch(Dispatchers.IO) {

            db.getCancionDao().delete(cancion)
            cargarCanciones()

            launch(Dispatchers.Main) {
                Toast.makeText(this@MainActivity, R.string.cancion_borrada,
                    Toast.LENGTH_SHORT).show()
            }
        }
    }

}