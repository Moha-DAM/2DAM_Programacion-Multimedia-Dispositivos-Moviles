package es.elorrieta.eval1_pmdm_mohammedaouragh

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
import es.elorrieta.eval1_pmdm_mohammedaouragh.bd.AppDatabase
import es.elorrieta.eval1_pmdm_mohammedaouragh.bd.DatosIniciales
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

// Pantalla 1 - Login. Es la que se abre al arrancar la App (MAIN + LAUNCHER en el Manifest)
class LoginActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        // TEMA E IDIOMA guardados en SharedPreferences (UD4.4).
        // Se aplican ANTES de super.onCreate para que la pantalla ya salga bien
        val prefs = getSharedPreferences("app_prefs", MODE_PRIVATE)

        // ⚠️ Esto no está en los temas: tema claro/oscuro con AppCompatDelegate
        if (prefs.getBoolean("temaOscuro", false)) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        }

        // Idioma (UD2.3): solo si es distinto del actual (si no, la pantalla se recarga sin parar)
        val idioma = prefs.getString("idioma", "es")
        if (AppCompatDelegate.getApplicationLocales().toLanguageTags() != idioma) {
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(idioma))
        }

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)

        // Código de la plantilla: deja espacio para que nada quede debajo de las barras del sistema
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // ROOM (UD4.2): si la base de datos está vacía, cargamos los datos de prueba
        val db = AppDatabase(this)
        lifecycleScope.launch(Dispatchers.IO) {
            DatosIniciales.cargarSiVacia(db)
        }

        val etLogin = findViewById<EditText>(R.id.etLogin)
        val etPass = findViewById<EditText>(R.id.etPass)
        val cbRecordar = findViewById<CheckBox>(R.id.cbRecordar)
        val btnEntrar = findViewById<Button>(R.id.btnEntrar)

        // RECORDARME (leer, UD4.4): si se marcó la última vez, rellenamos los campos
        if (prefs.getBoolean("recordar", false)) {
            cbRecordar.isChecked = true
            etLogin.setText(prefs.getString("login", ""))
            etPass.setText(prefs.getString("pass", ""))
        }

        // Entrar: buscamos el usuario en ROOM (hilo IO) y respondemos en el hilo principal
        btnEntrar.setOnClickListener {
            val login = etLogin.text.toString()
            val pass = etPass.text.toString()

            lifecycleScope.launch(Dispatchers.IO) {
                // SELECT * FROM t_usuarios WHERE login = ? AND pass = ?  (null si no existe)
                val usuario = db.getUsuarioDao().login(login, pass)

                // Dentro de la corrutina, el Context se escribe this@LoginActivity
                launch(Dispatchers.Main) {
                    if (usuario == null) {
                        Toast.makeText(this@LoginActivity, R.string.error_login, Toast.LENGTH_SHORT).show()
                    } else {
                        // RECORDARME (guardar): los datos solo si la casilla está marcada
                        val editor = prefs.edit()
                        editor.putBoolean("recordar", cbRecordar.isChecked)
                        if (cbRecordar.isChecked) {
                            editor.putString("login", login)
                            editor.putString("pass", pass)
                        }
                        editor.apply()

                        // Intent explícito (UD3.2): abrimos la lista con el nombre y el id del usuario
                        val intent = Intent(this@LoginActivity, ListaActivity::class.java)
                        intent.putExtra("nombreUsuario", usuario.nombre)
                        intent.putExtra("usuarioId", usuario.id)
                        startActivity(intent)
                    }
                }
            }
        }
    }
}
