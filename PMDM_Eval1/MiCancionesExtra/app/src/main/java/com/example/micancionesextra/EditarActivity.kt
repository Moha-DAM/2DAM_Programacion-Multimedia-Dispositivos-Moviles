package com.example.micancionesextra

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.micancionesextra.room.MyRoomDatabase
import com.example.micancionesextra.room.entities.Cancion
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

// EXTRA: Pantalla 4 - Editar: recibe la canción de la lista, la cambia en ROOM y vuelve
class EditarActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_editar)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val etTitulo = findViewById<EditText>(R.id.etTitulo)
        val etAutor = findViewById<EditText>(R.id.etAutor)
        val etUrl = findViewById<EditText>(R.id.etUrl)

        // Intent explícito (UD3.2): los datos llegan de la lista con putExtra
        val id = intent.getLongExtra("id", 0L)
        etTitulo.setText(intent.getStringExtra("titulo"))
        etAutor.setText(intent.getStringExtra("autor"))
        etUrl.setText(intent.getStringExtra("url"))

        val db = MyRoomDatabase(this) // Singleton

        val btnModificar = findViewById<Button>(R.id.btnModificar)
        val btnVolver = findViewById<Button>(R.id.btnVolver)

        // UPDATE: con el mismo id, ROOM cambia esa fila
        btnModificar.setOnClickListener {
            val titulo = etTitulo.text.toString()
            val autor = etAutor.text.toString()
            val url = etUrl.text.toString()

            if (titulo.isEmpty() || autor.isEmpty() || url.isEmpty()) {
                Toast.makeText(this, R.string.error_campos, Toast.LENGTH_SHORT).show()
            } else {
                val cancion = Cancion(id, titulo, autor, url)
                lifecycleScope.launch(Dispatchers.IO) {
                    db.getCancionDao().update(cancion)
                    launch(Dispatchers.Main) {
                        Toast.makeText(this@EditarActivity, R.string.cancion_modificada,
                            Toast.LENGTH_SHORT).show()
                        finish() // vuelve a la lista: su onResume la recarga
                    }
                }
            }
        }

        btnVolver.setOnClickListener { finish() } // vuelve sin cambiar nada
    }
}
