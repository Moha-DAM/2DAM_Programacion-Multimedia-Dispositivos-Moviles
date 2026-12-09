package com.example.ud32_intentsimpl_google_youtube_maps

import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

// Ejercicio 18 – INTENTS IMPLÍCITOS (UD3.2, apartado 2.5):
// no decimos QUÉ App abre, solo la ACCIÓN y los DATOS (Uri). Android busca la App.
class MainActivity : AppCompatActivity() {

    private lateinit var imgFoto: ImageView

    // FOTO – Paso 1, callback (atributo): recibe la foto de la App de cámara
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

        val etUrl: EditText = findViewById(R.id.etUrl)
        val etLatitud: EditText = findViewById(R.id.etLatitud)
        val etLongitud: EditText = findViewById(R.id.etLongitud)
        val etEmail: EditText = findViewById(R.id.etEmail)
        val btnWeb: Button = findViewById(R.id.btnWeb)
        val btnMapa: Button = findViewById(R.id.btnMapa)
        val btnEmail: Button = findViewById(R.id.btnEmail)
        val etTelefono: EditText = findViewById(R.id.etTelefono)
        val btnMarcador: Button = findViewById(R.id.btnMarcador)
        val btnFoto: Button = findViewById(R.id.btnFoto)
        imgFoto = findViewById(R.id.imgFoto)

        // IR A WEB: ACTION_VIEW + https://...
        btnWeb.setOnClickListener {
            var url = etUrl.text.toString().trim()
            if (url.isEmpty()) {
                Toast.makeText(this, R.string.error_url, Toast.LENGTH_SHORT).show()
            } else {
                // Sin https:// no funciona: si falta, lo añadimos
                if (!url.startsWith("http")) {
                    url = "https://" + url
                }
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                abrir(intent)
            }
        }

        // IR A MAPA: ACTION_VIEW + geo:latitud,longitud
        btnMapa.setOnClickListener {
            val latitud = etLatitud.text.toString().trim().toDoubleOrNull()
            val longitud = etLongitud.text.toString().trim().toDoubleOrNull()
            if (latitud == null || longitud == null) {
                Toast.makeText(this, R.string.error_coordenadas, Toast.LENGTH_SHORT).show()
            } else {
                // ?q= pone una chincheta en ese punto
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=$latitud,$longitud"))
                abrir(intent)
            }
        }

        // ENVIAR EMAIL: ACTION_SENDTO + mailto:, con el asunto como extra
        btnEmail.setOnClickListener {
            val email = etEmail.text.toString().trim()
            if (!email.contains("@")) {
                Toast.makeText(this, R.string.error_email, Toast.LENGTH_SHORT).show()
            } else {
                val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$email"))
                intent.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.asunto_email))
                abrir(intent)
            }
        }

        // ABRIR MARCADOR: ACTION_DIAL + tel: (escribe el número, no llama)
        btnMarcador.setOnClickListener {
            val telefono = etTelefono.text.toString().trim()
            if (telefono.isEmpty()) {
                Toast.makeText(this, R.string.error_telefono, Toast.LENGTH_SHORT).show()
            } else {
                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$telefono"))
                abrir(intent)
            }
        }

        // HACER FOTO: required="false" en el Manifest, comprobamos si hay cámara
        if (!packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY)) {
            btnFoto.isEnabled = false
            Toast.makeText(this, R.string.sin_camara, Toast.LENGTH_LONG).show()
        }

        // FOTO – Paso 2, Intent: abrimos la cámara y esperamos la respuesta
        btnFoto.setOnClickListener {
            val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
            cameraLauncher.launch(intent)
        }
    }

    // Lanza el Intent implícito. Si hay varias Apps, Android pregunta cuál usar.
    // Si no hay ninguna App, el catch evita que se cierre (lo que recomienda Android 11+)
    private fun abrir(intent: Intent) {
        try {
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, R.string.error_sin_app, Toast.LENGTH_LONG).show()
        }
    }
}
