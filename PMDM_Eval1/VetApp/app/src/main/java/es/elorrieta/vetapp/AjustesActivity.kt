package es.elorrieta.vetapp

import android.content.Context
import android.os.Bundle
import android.widget.Button
import android.widget.RadioGroup
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

// Pantalla 4 - Ajustes: tema e idioma, guardados en SharedPreferences (UD4.4).
// Se abre desde Mascotas con un Intent explícito (UD3.2)
// ⚠️ No está en los temas: AppCompatDelegate (cambiar el tema y el idioma de la App)
class AjustesActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_ajustes)

        // Código de la plantilla: deja espacio para que nada quede debajo de las barras del sistema
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val prefs = getSharedPreferences("vet_prefs", Context.MODE_PRIVATE)
        val rgTema = findViewById<RadioGroup>(R.id.rgTema)
        val rgIdioma = findViewById<RadioGroup>(R.id.rgIdioma)
        val btnVolver = findViewById<Button>(R.id.btnVolver)

        // 1) Marcamos lo que está guardado (ANTES de poner los listeners,
        //    para que no se ejecuten al abrir la pantalla)
        if (prefs.getBoolean("temaOscuro", false)) {
            rgTema.check(R.id.rbOscuro)
        } else {
            rgTema.check(R.id.rbClaro)
        }
        if (prefs.getString("idioma", "es") == "en") {
            rgIdioma.check(R.id.rbIngles)
        } else {
            rgIdioma.check(R.id.rbCastellano)
        }

        // 2) TEMA: guardamos la elección y la aplicamos.
        //    Android recrea todas las Activities abiertas, así que se ve al momento en todas
        rgTema.setOnCheckedChangeListener { _, idMarcado ->
            val oscuro = idMarcado == R.id.rbOscuro
            val editor = prefs.edit()
            editor.putBoolean("temaOscuro", oscuro)
            editor.apply()

            if (oscuro) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            }
        }

        // 3) IDIOMA: guardamos la elección y la aplicamos (Android recarga las pantallas)
        rgIdioma.setOnCheckedChangeListener { _, idMarcado ->
            var idioma = "es"
            if (idMarcado == R.id.rbIngles) {
                idioma = "en"
            }
            val editor = prefs.edit()
            editor.putString("idioma", idioma)
            editor.apply()

            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(idioma))
        }

        // Volver: finish() cierra Ajustes y se vuelve a Mascotas
        btnVolver.setOnClickListener {
            finish()
        }
    }
}
