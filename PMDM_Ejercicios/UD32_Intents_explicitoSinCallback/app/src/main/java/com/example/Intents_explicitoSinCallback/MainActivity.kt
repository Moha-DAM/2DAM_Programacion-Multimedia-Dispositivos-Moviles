package com.example.Intents_explicitoSinCallback

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

// ACTIVITY 1 (la pantalla que se abre al arrancar la App, por el LAUNCHER del Manifest)
// Ejemplo de INTENT EXPLÍCITO SIN CALLBACK (UD3.2, apartados 2.2 y 2.3):
//   - Abre Activity2 y le PASA datos con putExtra.
//   - Activity2 NO devuelve nada: por eso no hace falta registerForActivityResult (callback).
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

        val btn_ir : Button = findViewById(R.id.buttonIr)

        btn_ir.setOnClickListener {
            // Paso 1 – Intent EXPLÍCITO: decimos exactamente qué Activity queremos abrir.
            //   this                  = desde dónde (esta Activity)
            //   Activity2::class.java = a dónde (la clase de la otra Activity)
            val intent = Intent(this, Activity2::class.java)

            // Paso 2 – Metemos los datos en el Intent: putExtra(clave, valor).
            // La clave ("Nombre", "Edad") tiene que ser IDÉNTICA en Activity2,
            // también en mayúsculas/minúsculas: "Edad" no es lo mismo que "edad".
            intent.putExtra("Nombre" , "Mohammed Aouragh")
            intent.putExtra("Edad" , 45)

            // Paso 3 – Abrimos Activity2.
            // Esta Activity NO se cierra: se queda debajo, en la PILA, esperando.
            // Cuando Activity2 haga finish() (o se pulse "atrás"), volvemos aquí tal como estábamos.
            startActivity(intent)
        }


    }
}
