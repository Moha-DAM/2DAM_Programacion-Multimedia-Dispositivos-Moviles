package com.example.ud32_intentsexplicito_minijuegofriki

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

// PREGUNTA 10: recibe los aciertos, suma 1 si se acierta y los pasa a la siguiente pantalla
class Pregunta10Activity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_pregunta10)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Aciertos que llegan de la pantalla anterior (misma clave "Puntos")
        val puntos = intent.getIntExtra("Puntos", 0)

        val txtNumero: TextView = findViewById(R.id.txtNumero)
        val txtPuntos: TextView = findViewById(R.id.txtPuntos)
        val rgRespuestas: RadioGroup = findViewById(R.id.rgRespuestas)
        val btnSiguiente: Button = findViewById(R.id.btnSiguiente)

        txtNumero.text = getString(R.string.txt_numero, 10)
        txtPuntos.text = getString(R.string.txt_aciertos, puntos)

        btnSiguiente.setOnClickListener {
            // id del RadioButton marcado, o -1 si no hay ninguno
            val idMarcado = rgRespuestas.checkedRadioButtonId
            if (idMarcado == -1) {
                Toast.makeText(this, R.string.msg_elige, Toast.LENGTH_SHORT).show()
            } else {
                // La respuesta correcta de esta pregunta es la opción 2
                var nuevosPuntos = puntos
                if (idMarcado == R.id.rbOpcion2) {
                    nuevosPuntos++
                    Toast.makeText(this, R.string.msg_correcto, Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, R.string.msg_fallo, Toast.LENGTH_SHORT).show()
                }

                // Pasamos los aciertos a la siguiente pantalla
                val intent = Intent(this, ResultadoActivity::class.java)
                intent.putExtra("Puntos", nuevosPuntos)
                startActivity(intent)

                // Cerramos esta pregunta: la pila no crece y no se puede volver a contestarla
                finish()
            }
        }
    }
}
