package com.example.ud32_intentsexplicito_minijuegofriki

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

// RESULTADO: muestra los aciertos finales
class ResultadoActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_resultado)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Aciertos que llegan de la pregunta 10
        val puntos = intent.getIntExtra("Puntos", 0)

        val txtResultado: TextView = findViewById(R.id.txtResultado)
        val btnReiniciar: Button = findViewById(R.id.btnReiniciar)

        txtResultado.text = getString(R.string.txt_resultado, puntos)

        btnReiniciar.setOnClickListener {
            // finish() y NO un Intent: las preguntas ya se cerraron,
            // así que debajo solo queda la portada (MainActivity)
            finish()
        }
    }
}
