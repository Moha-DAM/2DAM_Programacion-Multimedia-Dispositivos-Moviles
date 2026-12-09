package com.example.Intents_explicitoSinCallback

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

// ACTIVITY 2 (la secundaria). Se creó con New › Activity › Empty Views Activity,
// así Android Studio la registró sola en el AndroidManifest.xml.
// Recibe los datos que le manda MainActivity y los muestra. No devuelve nada.
class Activity2 : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_2)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val btn_volver : Button = findViewById(R.id.buttonVolver)
        val nombre2 : TextView = findViewById(R.id.textNombre)
        val edad2 : TextView = findViewById(R.id.textEdad)

        // Recogemos los datos. "intent" (en minúscula) es el Intent que ABRIÓ esta Activity:
        // ya existe, no lo creamos nosotros. Usamos las MISMAS claves que en putExtra.
        //   getStringExtra devuelve String? (null si la clave no existe).
        //   AJUSTE: ?: "" = si llega null, usamos un texto vacío.
        val nombre1 = intent.getStringExtra("Nombre") ?: ""
        //   getIntExtra necesita un valor por defecto (0) por si la clave no llega.
        val edad1 = intent.getIntExtra("Edad",0)

        // AJUSTE: los textos con su etiqueta salen de strings.xml (%1$s = el nombre, %1$d = la edad).
        // Así no hay textos escritos en el código y Android Studio no marca aviso amarillo.
        nombre2.text = getString(R.string.txt_nombre, nombre1)
        edad2.text = getString(R.string.txt_edad, edad1)

        // VOLVER: finish() cierra ESTA Activity, la saca de la pila y se ve otra vez MainActivity.
        // ¡Nunca se vuelve con otro Intent a MainActivity! Eso crearía una MainActivity NUEVA encima.
        btn_volver.setOnClickListener {
           finish()
        }
    }
}
