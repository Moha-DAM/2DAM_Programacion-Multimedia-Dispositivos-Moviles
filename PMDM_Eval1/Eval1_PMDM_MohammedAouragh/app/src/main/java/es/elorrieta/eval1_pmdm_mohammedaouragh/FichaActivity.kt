package es.elorrieta.eval1_pmdm_mohammedaouragh

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import es.elorrieta.eval1_pmdm_mohammedaouragh.bd.AppDatabase
import es.elorrieta.eval1_pmdm_mohammedaouragh.bd.entidades.Elemento
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream

// Pantalla 3 - Ficha: crear, modificar y eliminar (CRUD) + foto + llamar + email + abrir enlace.
// Se abre desde la lista con un Intent que lleva el id del elemento (0 = nuevo)
class FichaActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase
    private lateinit var etNombre: EditText
    private lateinit var etCategoria: EditText
    private lateinit var etNivel: EditText
    private lateinit var etTelefono: EditText
    private lateinit var etEmail: EditText
    private lateinit var etUrl: EditText
    private lateinit var imgFoto: ImageView
    private lateinit var btnEliminar: Button
    private lateinit var btnLlamar: Button
    private lateinit var btnEmail: Button
    private lateinit var btnAbrirEnlace: Button

    private var elementoId: Long = 0L            // 0 = elemento nuevo
    private var elementoActual: Elemento? = null // el elemento leído de ROOM (si ya existía)
    private var foto: ByteArray? = null          // la foto: nueva o la que ya tenía

    // ---------- CÁMARA (UD3.2) ----------
    // Paso 1 - Callback: aquí llega la foto que devuelve la cámara
    private val camaraLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { resultado ->
        if (resultado.resultCode == Activity.RESULT_OK) {
            val bitmap = resultado.data?.extras?.get("data") as? Bitmap
            if (bitmap != null) {
                imgFoto.setImageBitmap(bitmap)
                // Pasamos la imagen a bytes para guardarla en ROOM al pulsar Guardar.
                // compress() es lento y Android obliga a hacerlo en un hilo secundario (@WorkerThread):
                // lo hacemos en una corrutina con Dispatchers.IO, igual que con ROOM (UD4.2)
                lifecycleScope.launch(Dispatchers.IO) {
                    val salida = ByteArrayOutputStream()
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 90, salida)
                    val bytes = salida.toByteArray()
                    // Volvemos al hilo principal para guardar los bytes en la variable de la pantalla
                    launch(Dispatchers.Main) {
                        foto = bytes
                    }
                }
            } else {
                Toast.makeText(this, R.string.error_foto, Toast.LENGTH_SHORT).show()
            }
        }
    }

    // ⚠️ Esto no está en los temas: pedir el permiso de cámara en tiempo de ejecución.
    // El callback recibe true (el usuario acepta) o false (lo niega)
    private val permisoLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido) {
            abrirCamara()
        } else {
            // El usuario ha dicho que NO: avisamos y la App sigue funcionando
            Toast.makeText(this, R.string.permiso_denegado, Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_ficha)

        // Código de la plantilla: deja espacio para que nada quede debajo de las barras del sistema
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        db = AppDatabase(this)

        // Intent (UD3.2): el id que nos envía la lista con putExtra (0 = nuevo)
        elementoId = intent.getLongExtra("elementoId", 0L)

        // Controles
        etNombre = findViewById(R.id.etNombre)
        etCategoria = findViewById(R.id.etCategoria)
        etNivel = findViewById(R.id.etNivel)
        etTelefono = findViewById(R.id.etTelefono)
        etEmail = findViewById(R.id.etEmail)
        etUrl = findViewById(R.id.etUrl)
        imgFoto = findViewById(R.id.imgFoto)
        btnEliminar = findViewById(R.id.btnEliminar)
        btnLlamar = findViewById(R.id.btnLlamar)
        btnEmail = findViewById(R.id.btnEmail)
        btnAbrirEnlace = findViewById(R.id.btnAbrirEnlace)
        val txtTitulo = findViewById<TextView>(R.id.txtTituloFicha)
        val btnFoto = findViewById<Button>(R.id.btnFoto)
        val btnGuardar = findViewById<Button>(R.id.btnGuardar)
        val btnVolver = findViewById<Button>(R.id.btnVolver)

        // ¿Tiene cámara el móvil? (UD3.2). En el Manifest pusimos required="false",
        // y el tema dice que entonces es "nuestra responsabilidad" comprobarlo.
        // Si no tiene cámara, ocultamos el botón de la foto
        val hayCamara = packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY)
        if (!hayCamara) {
            btnFoto.visibility = View.GONE
        }

        // Botones
        btnFoto.setOnClickListener { pedirPermisoCamara() }
        btnGuardar.setOnClickListener { guardar() }
        btnEliminar.setOnClickListener { confirmarEliminar() }
        btnLlamar.setOnClickListener { llamar() }
        btnEmail.setOnClickListener { enviarEmail() }
        btnAbrirEnlace.setOnClickListener { abrirEnlace() }
        // Volver sin guardar (UD3.2): RESULT_CANCELED -> la lista sabe que no hay cambios y no recarga
        btnVolver.setOnClickListener {
            setResult(Activity.RESULT_CANCELED)
            finish()
        }

        if (elementoId == 0L) {
            // Elemento NUEVO: formulario vacío; todavía no se puede eliminar, llamar, enviar email ni abrir el enlace
            txtTitulo.text = getString(R.string.titulo_nuevo)
            btnEliminar.visibility = View.GONE
            btnLlamar.visibility = View.GONE
            btnEmail.visibility = View.GONE
            btnAbrirEnlace.visibility = View.GONE
            imgFoto.setImageResource(R.drawable.ic_sin_foto)
        } else {
            // Elemento que ya existe: cargamos sus datos de ROOM
            txtTitulo.text = getString(R.string.titulo_editar)
            cargarElemento()
        }
    }

    // READ: lee el elemento por su id y rellena el formulario
    private fun cargarElemento() {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val elemento = db.getElementoDao().getById(elementoId)

                launch(Dispatchers.Main) {
                    if (elemento == null) {
                        // Control de null: el elemento no existe -> avisamos y cerramos la Ficha
                        Toast.makeText(this@FichaActivity, R.string.error_elemento, Toast.LENGTH_SHORT).show()
                        finish()
                    } else {
                        elementoActual = elemento
                        etNombre.setText(elemento.nombre)
                        etCategoria.setText(elemento.categoria)
                        etNivel.setText(elemento.nivel.toString())
                        etTelefono.setText(elemento.telefono)   // si es null, queda vacío
                        etEmail.setText(elemento.email)
                        etUrl.setText(elemento.url)

                        // Foto guardada o imagen "sin foto"
                        foto = elemento.foto
                        val fotoGuardada = elemento.foto
                        if (fotoGuardada != null) {
                            imgFoto.setImageBitmap(BitmapFactory.decodeByteArray(fotoGuardada, 0, fotoGuardada.size))
                        } else {
                            imgFoto.setImageResource(R.drawable.ic_sin_foto)
                        }

                        // Los botones Llamar, Enviar email y Abrir enlace solo se ven si hay teléfono / email / enlace
                        if (elemento.telefono.isNullOrEmpty()) {
                            btnLlamar.visibility = View.GONE
                        } else {
                            btnLlamar.visibility = View.VISIBLE
                        }
                        if (elemento.email.isNullOrEmpty()) {
                            btnEmail.visibility = View.GONE
                        } else {
                            btnEmail.visibility = View.VISIBLE
                        }
                        if (elemento.url.isNullOrEmpty()) {
                            btnAbrirEnlace.visibility = View.GONE
                        } else {
                            btnAbrirEnlace.visibility = View.VISIBLE
                        }
                    }
                }
            } catch (e: Exception) {
                launch(Dispatchers.Main) {
                    Toast.makeText(this@FichaActivity, R.string.error_bd, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    // CREATE o UPDATE: comprueba los campos y guarda en ROOM
    private fun guardar() {
        val nombre = etNombre.text.toString().trim()
        val categoria = etCategoria.text.toString().trim()
        val nivel = etNivel.text.toString().toIntOrNull()     // null si no es un número
        val telefono = etTelefono.text.toString().trim()
        val email = etEmail.text.toString().trim()
        val url = etUrl.text.toString().trim()

        if (nombre.isEmpty() || categoria.isEmpty()) {
            // Error 1: faltan campos obligatorios
            Toast.makeText(this, R.string.error_campos, Toast.LENGTH_SHORT).show()
        } else if (nombre.length < 2 || nombre.length > 30) {
            // Error 2: validación de longitud (como el Ejercicio 8 de UD2.1)
            Toast.makeText(this, R.string.error_nombre_longitud, Toast.LENGTH_SHORT).show()
        } else if (nivel == null || nivel < 1) {
            // Error 3: el nivel no es un número válido
            Toast.makeText(this, R.string.error_nivel, Toast.LENGTH_SHORT).show()
        } else if (telefono.isNotEmpty() && telefono.length != 9) {
            // Error 4: si hay teléfono, tiene que tener 9 cifras
            // (maxLength="9" en el XML ya no deja escribir más; aquí comprobamos que no falten)
            Toast.makeText(this, R.string.error_telefono, Toast.LENGTH_SHORT).show()
        } else if (email.isNotEmpty() && !email.contains("@")) {
            // Error 5: un email sin @ no es válido
            Toast.makeText(this, R.string.error_email, Toast.LENGTH_SHORT).show()
        } else {
            // Los campos opcionales vacíos se guardan como null
            val telefonoFinal = if (telefono.isEmpty()) null else telefono
            val emailFinal = if (email.isEmpty()) null else email
            val urlFinal = if (url.isEmpty()) null else url

            // id = 0 si es nuevo (ROOM le da uno nuevo); su id de siempre si ya existía
            val elemento = Elemento(
                id = elementoId,
                nombre = nombre,
                categoria = categoria,
                nivel = nivel,
                telefono = telefonoFinal,
                email = emailFinal,
                url = urlFinal,
                foto = foto
            )

            lifecycleScope.launch(Dispatchers.IO) {
                try {
                    if (elementoId == 0L) {
                        db.getElementoDao().insert(elemento)     // CREATE
                    } else {
                        db.getElementoDao().update(elemento)     // UPDATE
                    }
                    launch(Dispatchers.Main) {
                        // Retorno de resultados (UD3.2): devolvemos un DATO a la lista (el mensaje)
                        // con putExtra + setResult(RESULT_OK, intent) y cerramos la Ficha.
                        // La lista lee el mensaje, lo enseña y se recarga
                        val datos = Intent()
                        datos.putExtra("mensaje", getString(R.string.elemento_guardado, nombre))
                        setResult(Activity.RESULT_OK, datos)
                        finish()
                    }
                } catch (e: Exception) {
                    launch(Dispatchers.Main) {
                        Toast.makeText(this@FichaActivity, R.string.error_bd, Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    // ⚠️ Esto no está en los temas: AlertDialog para confirmar antes de borrar
    private fun confirmarEliminar() {
        val elemento = elementoActual
        if (elemento != null) {
            AlertDialog.Builder(this)
                .setTitle(R.string.eliminar_titulo)
                .setMessage(R.string.eliminar_mensaje)
                .setPositiveButton(R.string.si) { _, _ ->
                    eliminar(elemento)
                }
                .setNegativeButton(R.string.cancelar, null)   // null: solo cierra el diálogo
                .show()
        }
    }

    // DELETE: borra el elemento de ROOM y vuelve a la lista
    private fun eliminar(elemento: Elemento) {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                db.getElementoDao().delete(elemento)
                launch(Dispatchers.Main) {
                    // Igual que al guardar: devolvemos el mensaje y RESULT_OK para que la lista se recargue.
                    // (Sus filas de t_completados se borran solas: onDelete = CASCADE)
                    val datos = Intent()
                    datos.putExtra("mensaje", getString(R.string.elemento_eliminado, elemento.nombre))
                    setResult(Activity.RESULT_OK, datos)
                    finish()
                }
            } catch (e: Exception) {
                launch(Dispatchers.Main) {
                    Toast.makeText(this@FichaActivity, R.string.error_bd, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    // Si ya tenemos el permiso, abrimos la cámara; si no, se lo pedimos al usuario
    private fun pedirPermisoCamara() {
        val permiso = ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
        if (permiso == PackageManager.PERMISSION_GRANTED) {
            abrirCamara()
        } else {
            permisoLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    // Paso 2 - Intent (UD3.2): pedimos a la App de la cámara que haga una foto
    private fun abrirCamara() {
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        try {
            camaraLauncher.launch(intent)
        } catch (e: Exception) {
            Toast.makeText(this, R.string.error_camara, Toast.LENGTH_SHORT).show()
        }
    }

    // Intent implícito (UD3.2): ACTION_DIAL abre el marcador con el número ya escrito.
    // No llama directamente: el usuario decide si pulsa "llamar"
    private fun llamar() {
        val telefono = etTelefono.text.toString().trim()
        if (telefono.isNotEmpty()) {
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$telefono"))
            try {
                startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(this, R.string.error_llamar, Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Intent implícito (UD3.2): ACTION_SENDTO con "mailto:" abre una App de correo
    // con el destinatario y el asunto ya escritos; solo falta pulsar "enviar".
    // Un MAPA se abre igual: Intent(Intent.ACTION_VIEW, Uri.parse("geo:43.26271,-2.92528")) (Bilbao)
    private fun enviarEmail() {
        val email = etEmail.text.toString().trim()
        if (email.isNotEmpty()) {
            val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$email"))
            intent.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.asunto_email, etNombre.text.toString().trim()))
            try {
                startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(this, R.string.error_enviar_email, Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Intent implícito (UD3.2): ACTION_VIEW abre el enlace en el navegador o en la App de YouTube
    private fun abrirEnlace() {
        var direccion = etUrl.text.toString().trim()
        if (direccion.isNotEmpty()) {
            // Sin "https://" no funciona (lo avisa el tema): si falta, lo añadimos
            if (!direccion.startsWith("http")) {
                direccion = "https://$direccion"
            }
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(direccion))
            try {
                startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(this, R.string.error_enlace, Toast.LENGTH_SHORT).show()
            }
        }
    }
}
