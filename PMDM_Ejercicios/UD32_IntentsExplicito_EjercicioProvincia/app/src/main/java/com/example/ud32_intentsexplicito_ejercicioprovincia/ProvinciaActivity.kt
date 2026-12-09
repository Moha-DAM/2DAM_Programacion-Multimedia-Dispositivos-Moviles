package com.example.ud32_intentsexplicito_ejercicioprovincia

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

// ProvinciaActivity (Activity 2): elegir una provincia y DEVOLVERLA a MainActivity.
class ProvinciaActivity : AppCompatActivity() {
    private lateinit var btnAceptar : Button
    private lateinit var radioGroup : RadioGroup

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_provincia)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        radioGroup = findViewById(R.id.rgProvincia)
        btnAceptar = findViewById(R.id.btnAceptar)

        btnAceptar.setOnClickListener {
            // id del RadioButton marcado, o -1 si no hay ninguno
            val rdButtonId = radioGroup.checkedRadioButtonId

            // si no hay ninguno marcado, findViewById(-1) da null y la App se cerraba
            if (rdButtonId == -1) {
                Toast.makeText(this, R.string.sin_seleccion, Toast.LENGTH_SHORT).show()
            } else {
                // Texto del RadioButton marcado ("Vizcaya", "Navarra"...)
                val rdButtonSelecionado = findViewById<RadioButton>(rdButtonId)
                val provincia = rdButtonSelecionado.text.toString()

                // Intent vacío: solo es el "sobre" que lleva la respuesta de vuelta
                val respuesta = Intent()
                respuesta.putExtra("Provincia" , provincia)   // misma clave que lee MainActivity
                setResult(Activity.RESULT_OK, respuesta)      // "todo bien, aquí va la respuesta"

                finish()   // cerramos y volvemos a MainActivity (se ejecuta su callback)
            }
        }
    }
}
