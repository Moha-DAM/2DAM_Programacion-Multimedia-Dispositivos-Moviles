package com.example.ud32_intentsimpl_camarafoto

import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Button
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

// Ejercicio 20 – hacer una foto con la App de cámara (Intent implícito) y mostrarla
class MainActivity : AppCompatActivity() {

    private lateinit var imgFoto: ImageView

    // Paso 1 – Callback (atributo): recibe la foto de la App de cámara
    private val cameraLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val imageBitmap = result.data?.extras?.get("data") as? Bitmap   // miniatura
            if (imageBitmap != null) {
                imgFoto.setImageBitmap(imageBitmap)
            }
        } else {
            Toast.makeText(this, R.string.foto_cancelada, Toast.LENGTH_SHORT).show()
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

        val btnFoto: Button = findViewById(R.id.btnFoto)
        imgFoto = findViewById(R.id.imgFoto)

        // required="false" en el Manifest: comprobamos si hay cámara
        if (!packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY)) {
            btnFoto.isEnabled = false
            Toast.makeText(this, R.string.sin_camara, Toast.LENGTH_LONG).show()
        }

        // Paso 2 – Intent: abrimos la cámara y esperamos la foto
        btnFoto.setOnClickListener {
            val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
            cameraLauncher.launch(intent)
        }
    }
}
