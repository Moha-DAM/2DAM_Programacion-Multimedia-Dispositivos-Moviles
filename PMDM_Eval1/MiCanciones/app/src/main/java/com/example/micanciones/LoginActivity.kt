package com.example.micanciones

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.micanciones.room.DatosIniciales
import com.example.micanciones.room.MyRoomDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

// Pantalla 1 - Login: la primera que se abre (MAIN + LAUNCHER en el Manifest)
class LoginActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val etLogin = findViewById<EditText>(R.id.etLogin)
        val etPass = findViewById<EditText>(R.id.etPass)

        // RECORDARME (leer, UD4.4): si se marcó la última vez, escribimos usuario y contraseña
        val prefs = getSharedPreferences("app_prefs", MODE_PRIVATE)
        val cbRecordar = findViewById<CheckBox>(R.id.cbRecordar)
        if (prefs.getBoolean("recordar", false)) {
            cbRecordar.isChecked = true
            etLogin.setText(prefs.getString("login", ""))
            etPass.setText(prefs.getString("pass", ""))
        }

        // ROOM: datos de prueba si la base de datos está vacía (en el hilo IO)
        val db = MyRoomDatabase(this) // Singleton
        lifecycleScope.launch(Dispatchers.IO) {
            DatosIniciales.cargarSiVacia(db)
        }

        // Entrar: buscamos el usuario en ROOM
        val btnEntrar = findViewById<Button>(R.id.btnEntrar)
        btnEntrar.setOnClickListener {
            val login = etLogin.text.toString()
            val pass = etPass.text.toString()

            lifecycleScope.launch(Dispatchers.IO) {
                val usuario = db.getUsuarioDao().login(login, pass) // null si no existe
                launch(Dispatchers.Main) {
                    if (usuario == null) {
                        Toast.makeText(this@LoginActivity, R.string.error_login,
                            Toast.LENGTH_SHORT).show()
                    } else {
                        // RECORDARME (guardar): la casilla, el usuario y la contraseña
                        val editor = prefs.edit()
                        editor.putBoolean("recordar", cbRecordar.isChecked)
                        editor.putString("login", login)
                        editor.putString("pass", pass)
                        editor.apply()

                        // Intent explícito (UD3.2): abre la lista y le pasa el id del usuario
                        val intent = Intent(this@LoginActivity, MainActivity::class.java)
                        intent.putExtra("usuarioId", usuario.id)
                        startActivity(intent)

                        // Al volver: si no se recuerda, vaciamos los dos campos
                        if (!cbRecordar.isChecked) {
                            etLogin.setText("")
                            etPass.setText("")
                        }
                    }
                }
            }
        }

        // Registrarse: abre la pantalla de registro
        val btnRegistrarse = findViewById<Button>(R.id.btnRegistrarse)
        btnRegistrarse.setOnClickListener {
            val intent = Intent(this, RegistroActivity::class.java)
            startActivity(intent)
        }
    }
}