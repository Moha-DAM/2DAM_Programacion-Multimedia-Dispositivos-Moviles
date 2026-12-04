package es.elorrieta.academiaapp

import android.content.Context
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
import es.elorrieta.academiaapp.bd.AcademiaDatabase
import es.elorrieta.academiaapp.bd.DatosIniciales
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

// Pantalla 1 - Login. Es la Activity que se abre al arrancar la App (MAIN + LAUNCHER en el Manifest)
class LoginActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)

        // Código de la plantilla: deja espacio para que nada quede debajo de las barras del sistema
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // ROOM (UD4.2): si la base de datos está vacía, cargamos los datos de prueba.
        // Siempre en una corrutina con Dispatchers.IO (ROOM no funciona en el hilo principal).
        val db = AcademiaDatabase(this)
        lifecycleScope.launch(Dispatchers.IO) {
            DatosIniciales.cargarSiVacia(db)
        }

        // En una Activity, findViewById se llama directamente (no hace falta "view.")
        val etLogin = findViewById<EditText>(R.id.etLogin)
        val etPass = findViewById<EditText>(R.id.etPass)
        val cbRecordar = findViewById<CheckBox>(R.id.cbRecordar)
        val btnEntrar = findViewById<Button>(R.id.btnEntrar)

        // SharedPreferences (UD4.4): fichero privado de la App con pares clave-valor
        val prefs = getSharedPreferences("academia_prefs", Context.MODE_PRIVATE)

        // RECORDARME (leer): si la última vez se marcó la casilla, rellenamos los campos
        if (prefs.getBoolean("recordar", false)) {
            cbRecordar.isChecked = true
            etLogin.setText(prefs.getString("login", ""))
            etPass.setText(prefs.getString("pass", ""))
        }

        // RECORDARME (desmarcar): la App olvida el usuario para siempre
        cbRecordar.setOnCheckedChangeListener { _, marcado ->
            if (!marcado) {
                etLogin.setText("")
                etPass.setText("")
                val editor = prefs.edit()
                editor.putBoolean("recordar", false)
                editor.remove("login")
                editor.remove("pass")
                editor.apply()
            }
        }

        // Botón Entrar: comprobamos el alumno contra ROOM
        btnEntrar.setOnClickListener {
            val login = etLogin.text.toString().trim()
            val pass = etPass.text.toString()

            if (login.isEmpty() || pass.isEmpty()) {
                // Error 1: falta algún campo
                Toast.makeText(this, R.string.error_campos_vacios, Toast.LENGTH_SHORT).show()
            } else {
                // ROOM no se puede usar en el hilo principal: corrutina en el hilo IO
                lifecycleScope.launch(Dispatchers.IO) {
                    try {
                        // SELECT * FROM t_alumnos WHERE login = ? AND pass = ?
                        val alumno = db.getAlumnoDao().login(login, pass)

                        // Para tocar la pantalla (Toast, abrir otra Activity) volvemos al hilo principal.
                        // OJO: dentro de la corrutina "this" es la corrutina, no la Activity.
                        // Por eso el Context se escribe this@LoginActivity
                        launch(Dispatchers.Main) {
                            if (alumno == null) {
                                // Error 2: login o contraseña incorrectos
                                Toast.makeText(this@LoginActivity, R.string.error_login, Toast.LENGTH_SHORT).show()
                            } else {
                                val editor = prefs.edit()
                                // SESIÓN: guardamos el id del alumno (lo usan Cursos y Lecciones)
                                editor.putLong("alumnoId", alumno.id)
                                // RECORDARME (guardar): solo si la casilla está marcada
                                if (cbRecordar.isChecked) {
                                    editor.putBoolean("recordar", true)
                                    editor.putString("login", login)
                                    editor.putString("pass", pass)
                                }
                                editor.apply()

                                // Intent explícito (UD3.2): abrimos la pantalla de Cursos.
                                // No hacemos finish(): Login se queda en la pila y "Salir" vuelve aquí
                                val intent = Intent(this@LoginActivity, CursosActivity::class.java)
                                startActivity(intent)
                            }
                        }
                    } catch (e: Exception) {
                        // Error 3: fallo de la base de datos (la App no se cierra)
                        launch(Dispatchers.Main) {
                            Toast.makeText(this@LoginActivity, R.string.error_bd, Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        }
    }
}
