package com.example.micancionesextra2

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.micancionesextra2.room.MyRoomDatabase
import com.example.micancionesextra2.room.entities.Cancion
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

// EXTRA2: Pantalla 4 - Formulario: sirve para AÑADIR y para MODIFICAR una canción.
// Si llega sin datos (botón Añadir), el id es 0; si llega del lápiz, trae el id de la canción
class FormularioActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_formulario)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val etTitulo = findViewById<EditText>(R.id.etTitulo)
        val etAutor = findViewById<EditText>(R.id.etAutor)
        val etUrl = findViewById<EditText>(R.id.etUrl)

        // Intent explícito (UD3.2): los datos llegan de la lista con putExtra.
        // Al añadir no llega nada: id = 0 y los campos se quedan vacíos (null = vacío)
        val id = intent.getLongExtra("id", 0L)
        etTitulo.setText(intent.getStringExtra("titulo"))
        etAutor.setText(intent.getStringExtra("autor"))
        etUrl.setText(intent.getStringExtra("url"))

        val db = MyRoomDatabase(this) // Singleton

        val btnGuardar = findViewById<Button>(R.id.btnGuardar)
        val btnVolver = findViewById<Button>(R.id.btnVolver)

        btnGuardar.setOnClickListener {
            val titulo = etTitulo.text.toString()
            val autor = etAutor.text.toString()
            val url = etUrl.text.toString()

            if (titulo.isEmpty() || autor.isEmpty() || url.isEmpty()) {
                Toast.makeText(this, R.string.error_campos, Toast.LENGTH_SHORT).show()
            } else {
                val cancion = Cancion(id, titulo, autor, url)
                lifecycleScope.launch(Dispatchers.IO) {
                    // EXTRA2: id 0 = canción nueva; si no, es una que ya existe
                    if (id == 0L) {
                        db.getCancionDao().insertAll(cancion) // CREATE: ROOM le da un id nuevo
                    } else {
                        db.getCancionDao().update(cancion) // UPDATE: cambia la fila de ese id
                    }
                    launch(Dispatchers.Main) {
                        Toast.makeText(this@FormularioActivity, R.string.cancion_guardada,
                            Toast.LENGTH_SHORT).show()
                        finish() // vuelve a la lista: su onResume la recarga
                    }
                }
            }
        }

        btnVolver.setOnClickListener { finish() } // vuelve sin cambiar nada
    }
}
