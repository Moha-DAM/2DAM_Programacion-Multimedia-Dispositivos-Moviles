package es.elorrieta.vetapp

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import es.elorrieta.vetapp.bd.DatosIniciales
import es.elorrieta.vetapp.bd.VetDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

// Pantalla 1 - Login. Es la Activity que se abre al arrancar la App (MAIN + LAUNCHER en el Manifest)
class LoginActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        // ---------- TEMA E IDIOMA GUARDADOS (UD4.4) ----------
        // Se eligen en Ajustes y se guardan en SharedPreferences.
        // Se aplican al arrancar, ANTES de super.onCreate, para que la primera pantalla
        // ya salga con el tema y el idioma correctos.
        // ⚠️ AppCompatDelegate no está en los temas
        val prefs = getSharedPreferences("vet_prefs", Context.MODE_PRIVATE)

        if (prefs.getBoolean("temaOscuro", false)) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        }

        // Idioma: solo lo cambiamos si es distinto del actual
        // (si lo cambiáramos siempre, la pantalla se recargaría una y otra vez)
        val idioma = prefs.getString("idioma", "es") ?: "es"
        if (AppCompatDelegate.getApplicationLocales().toLanguageTags() != idioma) {
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(idioma))
        }

        // ---------- PANTALLA ----------
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)

        // Código de la plantilla: deja espacio para que nada quede debajo de las barras del sistema
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // ---------- ROOM (UD4.2) ----------
        // Si la base de datos está vacía, cargamos los datos de prueba (en el hilo IO)
        val db = VetDatabase(this)
        lifecycleScope.launch(Dispatchers.IO) {
            DatosIniciales.cargarSiVacia(db)
        }

        // ---------- LOGIN ----------
        val etLogin = findViewById<EditText>(R.id.etLogin)
        val etPass = findViewById<EditText>(R.id.etPass)
        val cbRecordar = findViewById<CheckBox>(R.id.cbRecordar)
        val btnEntrar = findViewById<Button>(R.id.btnEntrar)

        // RECORDARME (leer, UD4.4): si la última vez se marcó la casilla, rellenamos los campos.
        // Usamos el mismo fichero de SharedPreferences que el tema y el idioma ("vet_prefs")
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

        // Botón Entrar: comprobamos el veterinario contra ROOM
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
                        // SELECT * FROM t_veterinarios WHERE login = ? AND pass = ?
                        val veterinario = db.getVeterinarioDao().login(login, pass)

                        // Para tocar la pantalla (Toast, abrir otra Activity) volvemos al hilo principal.
                        // OJO: dentro de la corrutina "this" es la corrutina, no la Activity.
                        // Por eso el Context se escribe this@LoginActivity
                        launch(Dispatchers.Main) {
                            if (veterinario == null) {
                                // Error 2: login o contraseña incorrectos
                                Toast.makeText(this@LoginActivity, R.string.error_login, Toast.LENGTH_SHORT).show()
                            } else {
                                // Bienvenida con el nombre: texto con datos (%1$s en strings.xml)
                                val mensaje = getString(R.string.bienvenida, veterinario.nombre)
                                Toast.makeText(this@LoginActivity, mensaje, Toast.LENGTH_SHORT).show()

                                // RECORDARME (guardar): solo si la casilla está marcada
                                if (cbRecordar.isChecked) {
                                    val editor = prefs.edit()
                                    editor.putBoolean("recordar", true)
                                    editor.putString("login", login)
                                    editor.putString("pass", pass)
                                    editor.apply()
                                } else {
                                    // Si no quiere que le recordemos, vaciamos la contraseña:
                                    // si vuelve aquí con "atrás", tendrá que escribirla otra vez
                                    etPass.setText("")
                                }

                                // Intent explícito (UD3.2): abrimos la lista de mascotas.
                                // No hacemos finish(): el Login se queda en la pila y "atrás" en Mascotas vuelve aquí
                                val intent = Intent(this@LoginActivity, MascotasActivity::class.java)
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
