package com.example.Intents_explicitoSinCallback

import android.app.Activity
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

// ACTIVITY 2 (la secundaria). Se creó con New › Activity › Empty Views Activity,
// así Android Studio la registró sola en el AndroidManifest.xml.
// Recibe nombre y edad (ida) y DEVUELVE el puesto elegido en el RadioGroup (vuelta).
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
        val btn_aceptar : Button = findViewById(R.id.buttonAceptar)
        val rg_puesto : RadioGroup = findViewById(R.id.rgPuesto)
        val nombre2 : TextView = findViewById(R.id.textNombre)
        val edad2 : TextView = findViewById(R.id.textEdad)

        // IDA: recogemos los datos que mandó MainActivity con putExtra (mismas claves).
        // "intent" (en minúscula) es el Intent que ABRIÓ esta Activity: ya existe.
        val nombre1 = intent.getStringExtra("Nombre") ?: ""
        val edad1 = intent.getIntExtra("Edad",0)

        nombre2.text = getString(R.string.txt_nombre, nombre1)
        edad2.text = getString(R.string.txt_edad, edad1)

        // VUELTA CON DATOS: botón Aceptar
        btn_aceptar.setOnClickListener {
            // checkedRadioButtonId = id del RadioButton marcado, o -1 si no hay ninguno
            val idElegido = rg_puesto.checkedRadioButtonId
            if (idElegido == -1) {
                Toast.makeText(this, R.string.msg_elige, Toast.LENGTH_SHORT).show()
            } else {
                // Pasamos el RadioButton marcado a texto ("Contable" o "Comercial")
                val puesto = if (idElegido == R.id.rb_contable) {
                    getString(R.string.rb_contable)
                } else {
                    getString(R.string.rb_comercial)
                }

                // Intent VACÍO (sin this ni clase): no abre nada,
                // solo es el "sobre" que lleva la respuesta de vuelta a MainActivity.
                // Lo llamamos "respuesta" para no confundirlo con "intent" (el que nos abrió)
                val respuesta = Intent()
                respuesta.putExtra("Puesto", puesto)

                // RESULT_OK = "todo bien, aquí va la respuesta". Después cerramos con finish():
                // sin finish() la pantalla no se cierra y el callback de MainActivity no se ejecuta
                setResult(Activity.RESULT_OK, respuesta)
                finish()
            }
        }

        // VUELTA SIN DATOS: botón Volver = cancelar.
        // (El botón "atrás" del móvil también devuelve RESULT_CANCELED automáticamente)
        btn_volver.setOnClickListener {
            setResult(Activity.RESULT_CANCELED)
            finish()
        }
    }
}
