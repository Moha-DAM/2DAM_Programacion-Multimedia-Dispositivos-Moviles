package es.elorrieta.vetapp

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
import es.elorrieta.vetapp.bd.VetDatabase
import es.elorrieta.vetapp.bd.entidades.Mascota11
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream

// Pantalla 3 - Ficha de la mascota: crear, modificar y eliminar (CRUD) + foto + llamar.
// Se abre desde Mascotas con un Intent que lleva el id de la mascota (0 = nueva)
class FichaActivity : AppCompatActivity() {

    private lateinit var db: VetDatabase
    private lateinit var etNombre: EditText
    private lateinit var etEspecie: EditText
    private lateinit var etEdad: EditText
    private lateinit var etDueno: EditText
    private lateinit var etTelefono: EditText
    private lateinit var etObservaciones: EditText
    private lateinit var imgFoto: ImageView
    private lateinit var btnEliminar: Button
    private lateinit var btnLlamar: Button

    private var mascotaId: Long = 0L            // 0 = mascota nueva
    private var mascotaActual: Mascota11? = null  // la mascota leída de ROOM (si ya existía)
    private var foto: ByteArray? = null         // la foto: nueva o la que ya tenía

    // ---------- CÁMARA (UD3.2) ----------
    // Paso 1 - Callback: aquí llega la foto que devuelve la cámara
    private val camaraLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { resultado ->
        if (resultado.resultCode == Activity.RESULT_OK) {
            val bitmap = resultado.data?.extras?.get("data") as? Bitmap
            if (bitmap != null) {
                imgFoto.setImageBitmap(bitmap)
                // Pasamos la imagen a bytes para guardarla en ROOM al pulsar Guardar
                val salida = ByteArrayOutputStream()
                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, salida)
                foto = salida.toByteArray()
            } else {
                Toast.makeText(this, R.string.error_foto, Toast.LENGTH_SHORT).show()
            }
        }
    }

    // ⚠️ No está en los temas: pedir el permiso de cámara en tiempo de ejecución.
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

        db = VetDatabase(this)

        // Intent (UD3.2): el id de la mascota que nos envía Mascotas con putExtra (0 = nueva)
        mascotaId = intent.getLongExtra("mascotaId", 0L)

        // Controles
        etNombre = findViewById(R.id.etNombre)
        etEspecie = findViewById(R.id.etEspecie)
        etEdad = findViewById(R.id.etEdad)
        etDueno = findViewById(R.id.etDueno)
        etTelefono = findViewById(R.id.etTelefono)
        etObservaciones = findViewById(R.id.etObservaciones)
        imgFoto = findViewById(R.id.imgFoto)
        btnEliminar = findViewById(R.id.btnEliminar)
        btnLlamar = findViewById(R.id.btnLlamar)
        val txtTitulo = findViewById<TextView>(R.id.txtTituloFicha)
        val btnFoto = findViewById<Button>(R.id.btnFoto)
        val btnGuardar = findViewById<Button>(R.id.btnGuardar)
        val btnVolver = findViewById<Button>(R.id.btnVolver)

        // Botones
        btnFoto.setOnClickListener { pedirPermisoCamara() }
        btnGuardar.setOnClickListener { guardar() }
        btnEliminar.setOnClickListener { confirmarEliminar() }
        btnLlamar.setOnClickListener { llamarDueno() }
        // Volver sin guardar: finish() sin setResult -> Mascotas recibe RESULT_CANCELED y no recarga
        btnVolver.setOnClickListener { finish() }

        if (mascotaId == 0L) {
            // Mascota NUEVA: formulario vacío; todavía no se puede eliminar ni llamar
            txtTitulo.text = getString(R.string.titulo_nueva_mascota)
            btnEliminar.visibility = View.GONE
            btnLlamar.visibility = View.GONE
            imgFoto.setImageResource(R.drawable.ic_silueta)
        } else {
            // Mascota que ya existe: cargamos sus datos de ROOM
            txtTitulo.text = getString(R.string.titulo_editar_mascota)
            cargarMascota()
        }
    }

    // READ: lee la mascota por su id y rellena el formulario
    private fun cargarMascota() {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val mascota = db.getMascotaDao().getById(mascotaId)

                launch(Dispatchers.Main) {
                    if (mascota == null) {
                        // Control de null: la mascota no existe -> avisamos y cerramos la Ficha
                        Toast.makeText(this@FichaActivity, R.string.error_mascota, Toast.LENGTH_SHORT).show()
                        finish()
                    } else {
                        mascotaActual = mascota
                        etNombre.setText(mascota.nombre)
                        etEspecie.setText(mascota.especie)
                        etEdad.setText(mascota.edad.toString())
                        etDueno.setText(mascota.dueno)
                        etTelefono.setText(mascota.telefono)            // si es null, queda vacío
                        etObservaciones.setText(mascota.observaciones)

                        // Foto guardada o silueta
                        foto = mascota.foto
                        val fotoGuardada = mascota.foto
                        if (fotoGuardada != null) {
                            imgFoto.setImageBitmap(BitmapFactory.decodeByteArray(fotoGuardada, 0, fotoGuardada.size))
                        } else {
                            imgFoto.setImageResource(R.drawable.ic_silueta)
                        }

                        // El botón Llamar solo se ve si la mascota tiene teléfono
                        if (mascota.telefono.isNullOrEmpty()) {
                            btnLlamar.visibility = View.GONE
                        } else {
                            btnLlamar.visibility = View.VISIBLE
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
        val especie = etEspecie.text.toString().trim()
        val edad = etEdad.text.toString().toIntOrNull()     // null si no es un número
        val dueno = etDueno.text.toString().trim()
        val telefono = etTelefono.text.toString().trim()
        val observaciones = etObservaciones.text.toString().trim()

        if (nombre.isEmpty() || especie.isEmpty() || dueno.isEmpty()) {
            // Error 1: faltan campos obligatorios
            Toast.makeText(this, R.string.error_campos, Toast.LENGTH_SHORT).show()
        } else if (edad == null || edad < 0 || edad > 30) {
            // Error 2: la edad no es un número válido
            Toast.makeText(this, R.string.error_edad, Toast.LENGTH_SHORT).show()
        } else {
            // Los campos opcionales vacíos se guardan como null
            val telefonoFinal = if (telefono.isEmpty()) null else telefono
            val observacionesFinal = if (observaciones.isEmpty()) null else observaciones

            // id = 0 si es nueva (ROOM le da uno nuevo); su id de siempre si ya existía
            val mascota = Mascota11(
                id = mascotaId,
                nombre = nombre,
                especie = especie,
                edad = edad,
                dueno = dueno,
                telefono = telefonoFinal,
                observaciones = observacionesFinal,
                foto = foto
            )

            lifecycleScope.launch(Dispatchers.IO) {
                try {
                    if (mascotaId == 0L) {
                        db.getMascotaDao().insert(mascota)     // CREATE
                    } else {
                        db.getMascotaDao().update(mascota)     // UPDATE
                    }
                    launch(Dispatchers.Main) {
                        Toast.makeText(this@FichaActivity, R.string.mascota_guardada, Toast.LENGTH_SHORT).show()
                        // Retorno de resultados (UD3.2): avisamos a Mascotas de que hay cambios
                        // y cerramos la Ficha. Mascotas recibe RESULT_OK y recarga la lista
                        setResult(Activity.RESULT_OK)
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

    // ⚠️ No está en los temas: AlertDialog para confirmar antes de borrar
    private fun confirmarEliminar() {
        val mascota = mascotaActual
        if (mascota != null) {
            AlertDialog.Builder(this)
                .setTitle(R.string.eliminar_titulo)
                .setMessage(R.string.eliminar_mensaje)
                .setPositiveButton(R.string.si) { _, _ ->
                    eliminar(mascota)
                }
                .setNegativeButton(R.string.cancelar, null)   // null: solo cierra el diálogo
                .show()
        }
    }

    // DELETE: borra la mascota de ROOM y vuelve a la lista
    private fun eliminar(mascota: Mascota11) {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                db.getMascotaDao().delete(mascota)
                launch(Dispatchers.Main) {
                    Toast.makeText(this@FichaActivity, R.string.mascota_eliminada, Toast.LENGTH_SHORT).show()
                    // Igual que al guardar: RESULT_OK para que Mascotas recargue la lista
                    setResult(Activity.RESULT_OK)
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
    private fun llamarDueno() {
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
}
