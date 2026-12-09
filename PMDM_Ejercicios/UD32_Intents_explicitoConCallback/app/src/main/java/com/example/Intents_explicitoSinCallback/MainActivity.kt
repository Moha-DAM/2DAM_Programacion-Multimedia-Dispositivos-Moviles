package com.example.Intents_explicitoSinCallback

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

// ACTIVITY 1 (la pantalla que se abre al arrancar la App, por el LAUNCHER del Manifest)
// Ejemplo de INTENT EXPLÍCITO CON CALLBACK (UD3.2, apartados 2.3 y 2.4):
//   - Abre Activity2 y le PASA datos con putExtra (ida).
//   - Activity2 DEVUELVE el puesto elegido con setResult (vuelta).
//   - Para recibir esa respuesta necesitamos un CALLBACK: registerForActivityResult.
class MainActivity : AppCompatActivity() {

    // TextView donde mostraremos la respuesta de Activity2.
    // lateinit: le damos valor en onCreate (antes de que pueda llegar ninguna respuesta)
    private lateinit var textResultado: TextView

    // Paso 1 – CALLBACK: "cuando Activity2 se cierre, haz esto".
      // Se REGISTRA como atributo de la clase: fuera de onCreate y fuera del clic.
    private val getResult = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        // Este bloque se ejecuta al VOLVER de Activity2
        if (result.resultCode == Activity.RESULT_OK) {
            // Activity2 terminó con éxito: leemos el dato que nos devuelve (misma clave "Puesto").
            // result.data? lleva "?" porque podría no traer Intent; ?: "" = si es null, texto vacío
            val puesto = result.data?.getStringExtra("Puesto") ?: ""
            textResultado.text = getString(R.string.txt_resultado, puesto)
        } else {
            // RESULT_CANCELED: se pulsó Volver o el botón "atrás" del móvil
            Toast.makeText(this, R.string.msg_cancelado, Toast.LENGTH_SHORT).show()
        }
    }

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
        textResultado = findViewById(R.id.textResultado)

        btn_ir.setOnClickListener {
            // Paso 2 – Intent EXPLÍCITO con datos de IDA (igual que en la versión sin callback)
            val intent = Intent(this, Activity2::class.java)
            intent.putExtra("Nombre" , "Mohammed Aouragh")
            intent.putExtra("Edad" , 45)

            // Paso 3 – CAMBIO respecto a la versión sin callback:
            // en lugar de startActivity(intent) usamos getResult.launch(intent),
            // que significa "abre Activity2 y AVÍSAME (callback) cuando se cierre"
            getResult.launch(intent)
        }
    }
}
