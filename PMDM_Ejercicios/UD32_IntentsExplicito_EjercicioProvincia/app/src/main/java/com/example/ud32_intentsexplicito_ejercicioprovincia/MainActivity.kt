package com.example.ud32_intentsexplicito_ejercicioprovincia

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

// MainActivity (Activity 1): abre ProvinciaActivity y muestra la provincia que devuelve (Ejercicio 16)
class MainActivity : AppCompatActivity() {

    private lateinit var textResult: TextView

    // CALLBACK: se registra como atributo de la clase (fuera del clic).
    // Se ejecuta cuando ProvinciaActivity se cierra
    private val getResult = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            // Leemos la provincia con la misma clave "Provincia"
            val provincia = result.data?.getStringExtra("Provincia") ?: ""
            textResult.text = getString(R.string.txt_elige, provincia)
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
        val btn_select : Button = findViewById(R.id.btnSelect)
        textResult = findViewById(R.id.responseTxt)

        btn_select.setOnClickListener {
            // Intent explícito a ProvinciaActivity; launch = "ábrela y avísame cuando se cierre"
            val intent = Intent(this, ProvinciaActivity::class.java)
            getResult.launch(intent)
        }


    }
}
