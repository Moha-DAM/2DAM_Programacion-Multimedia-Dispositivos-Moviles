package com.example.micancionesextra2

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.micancionesextra2.room.MyRoomDatabase
import com.example.micancionesextra2.room.entities.Usuario
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

// Pantalla 2 - Registro: nombre, usuario, contraseña y foto con la cámara
class RegistroActivity : AppCompatActivity() {
    private lateinit var imgFoto: ImageView

    // CÁMARA (UD3.2): aquí llega la foto que hace la App de la cámara
    private val camaraLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { resultado ->
        if (resultado.resultCode == Activity.RESULT_OK) {
            val bitmap = resultado.data?.extras?.get("data") as Bitmap // la miniatura
            imgFoto.setImageBitmap(bitmap)
        }
    }

    // ⚠ Esto no está en los temas: pedir el permiso de cámara en tiempo de ejecución
    private val permisoLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido) {
            abrirCamara()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_registro)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        imgFoto = findViewById(R.id.imgFoto)
        val etNombre = findViewById<EditText>(R.id.etNombre)
        val etLogin = findViewById<EditText>(R.id.etLogin)
        val etPass = findViewById<EditText>(R.id.etPass)
        val db = MyRoomDatabase(this) // Singleton
        val btnFoto = findViewById<Button>(R.id.btnFoto)
        val btnVolver = findViewById<Button>(R.id.btnVolver)

        btnFoto.setOnClickListener { pedirPermisoCamara() }
        btnVolver.setOnClickListener { finish() } // vuelve al Login

        // Registrarse: guarda el usuario en ROOM y vuelve al Login
        val btnGuardar = findViewById<Button>(R.id.btnGuardar)
        btnGuardar.setOnClickListener {
            val nombre = etNombre.text.toString()
            val login = etLogin.text.toString()
            val pass = etPass.text.toString()

            if (nombre.isEmpty() || login.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, R.string.error_registro, Toast.LENGTH_SHORT).show()
            } else {
                val usuario = Usuario(nombre = nombre, login = login, pass = pass)
                lifecycleScope.launch(Dispatchers.IO) {
                    db.getUsuarioDao().insert(usuario) // CREATE
                    launch(Dispatchers.Main) {
                        Toast.makeText(this@RegistroActivity, R.string.usuario_registrado,
                            Toast.LENGTH_SHORT).show()
                        finish() // vuelve al Login
                    }
                }
            }
        }
    }

    // Si ya hay permiso, abrimos la cámara; si no, se lo pedimos al usuario
    private fun pedirPermisoCamara() {
        val permiso = ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
        if (permiso == PackageManager.PERMISSION_GRANTED) {
            abrirCamara()
        } else {
            permisoLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    // Intent implícito (UD3.2): pedimos a la App de la cámara que haga una foto
    private fun abrirCamara() {
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        camaraLauncher.launch(intent)
    }


}