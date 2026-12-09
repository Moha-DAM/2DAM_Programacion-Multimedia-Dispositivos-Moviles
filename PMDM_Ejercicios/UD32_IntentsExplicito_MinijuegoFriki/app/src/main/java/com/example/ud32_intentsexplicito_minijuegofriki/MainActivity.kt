package com.example.ud32_intentsexplicito_minijuegofriki

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

// PORTADA: empieza el juego. Se queda siempre al fondo de la pila
class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val btnEmpezar: Button = findViewById(R.id.btnEmpezar)

        btnEmpezar.setOnClickListener {
            // Intent explícito a la pregunta 1, empezando con 0 aciertos
            val intent = Intent(this, Pregunta1Activity::class.java)
            intent.putExtra("Puntos", 0)
            startActivity(intent)
        }
    }
}
