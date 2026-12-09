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

// Pantalla 3 - Ficha: crear, modificar y eliminar (CRUD) + foto + abrir enlace.
// Se abre desde la lista con un Intent que lleva el id del elemento (0 = nuevo)
class FichaActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase
    private lateinit var etNombre: EditText
    private lateinit var etCategoria: EditText
    private lateinit var etNivel: EditText
    private lateinit var etUrl: EditText
    private lateinit var imgFoto: ImageView
    private lateinit var btnEliminar: Button
    private lateinit var btnAbrirEnlace: Button

    private var elementoId: Long = 0L              // 0 = elemento nuevo
    private lateinit var elementoActual: Elemento  // el leído de ROOM (para poder eliminarlo)
    private var foto: ByteArray? = null            // la foto en bytes: nueva o la que ya tenía

    // CÁMARA (UD3.2): aquí llega la foto que hace la App de la cámara
    private val camaraLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { resultado ->
        if (resultado.resultCode == Activity.RESULT_OK) {
            val bitmap = resultado.data?.extras?.get("data") as Bitmap
            imgFoto.setImageBitmap(bitmap)
            // Pasamos la foto a bytes para guardarla en ROOM.
            // compress() es lento: Android obliga a hacerlo en el hilo IO
            lifecycleScope.launch(Dispatchers.IO) {
                val salida = ByteArrayOutputStream()
                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, salida)
                val bytes = salida.toByteArray()
                launch(Dispatchers.Main) {
                    foto = bytes
                }
            }
        }
    }

    // ⚠️ Esto no está en los temas: pedir el permiso de cámara en tiempo de ejecución.
    // Recibe true si el usuario acepta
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

        etNombre = findViewById(R.id.etNombre)
        etCategoria = findViewById(R.id.etCategoria)
        etNivel = findViewById(R.id.etNivel)
        etUrl = findViewById(R.id.etUrl)
        imgFoto = findViewById(R.id.imgFoto)
        btnEliminar = findViewById(R.id.btnEliminar)
        btnAbrirEnlace = findViewById(R.id.btnAbrirEnlace)
        val txtTitulo = findViewById<TextView>(R.id.txtTituloFicha)
        val btnFoto = findViewById<Button>(R.id.btnFoto)
        val btnGuardar = findViewById<Button>(R.id.btnGuardar)
        val btnVolver = findViewById<Button>(R.id.btnVolver)

        btnFoto.setOnClickListener { pedirPermisoCamara() }
        btnGuardar.setOnClickListener { guardar() }
        btnEliminar.setOnClickListener { confirmarEliminar() }
        btnAbrirEnlace.setOnClickListener { abrirEnlace() }
        btnVolver.setOnClickListener { finish() }   // volver sin guardar

        if (elementoId == 0L) {
            // NUEVO: formulario vacío; todavía no se puede eliminar ni abrir el enlace (aún no está guardado)
            txtTitulo.text = getString(R.string.titulo_nuevo)
            btnEliminar.visibility = View.GONE
            btnAbrirEnlace.visibility = View.GONE
        } else {
            // YA EXISTE: cargamos sus datos de ROOM
            txtTitulo.text = getString(R.string.titulo_editar)
            cargarElemento()
        }
    }

    // READ: lee el elemento por su id y rellena el formulario
    private fun cargarElemento() {
        lifecycleScope.launch(Dispatchers.IO) {
            val elemento = db.getElementoDao().getById(elementoId)

            launch(Dispatchers.Main) {
                elementoActual = elemento
                etNombre.setText(elemento.nombre)
                etCategoria.setText(elemento.categoria)
                etNivel.setText(elemento.nivel.toString())
                etUrl.setText(elemento.url)

                // Foto guardada: bytes -> imagen. Si no tiene, se queda la de "sin foto" del XML
                foto = elemento.foto
                val fotoGuardada = elemento.foto
                if (fotoGuardada != null) {
                    imgFoto.setImageBitmap(BitmapFactory.decodeByteArray(fotoGuardada, 0, fotoGuardada.size))
                }
            }
        }
    }

    // CREATE o UPDATE: id 0 = nuevo (insert); si no, update (ROOM busca la fila por el id)
    private fun guardar() {
        val nombre = etNombre.text.toString()
        val categoria = etCategoria.text.toString()
        val nivel = etNivel.text.toString().toIntOrNull()   // null si está vacío
        val url = etUrl.text.toString()

        if (nombre.isEmpty() || categoria.isEmpty() || nivel == null || url.isEmpty()) {
            Toast.makeText(this, R.string.error_campos, Toast.LENGTH_SHORT).show()
            return
        }

        val elemento = Elemento(
            id = elementoId,
            nombre = nombre,
            categoria = categoria,
            nivel = nivel,
            url = url,
            foto = foto
        )

        lifecycleScope.launch(Dispatchers.IO) {
            if (elementoId == 0L) {
                db.getElementoDao().insert(elemento)     // CREATE
            } else {
                db.getElementoDao().update(elemento)     // UPDATE
            }
            launch(Dispatchers.Main) {
                volverALista(getString(R.string.elemento_guardado, nombre))
            }
        }
    }

    // ⚠️ Esto no está en los temas: AlertDialog para confirmar antes de borrar
    private fun confirmarEliminar() {
        AlertDialog.Builder(this)
            .setTitle(R.string.eliminar_titulo)
            .setMessage(R.string.eliminar_mensaje)
            .setPositiveButton(R.string.si) { _, _ -> eliminar() }
            .setNegativeButton(R.string.cancelar, null)   // null: solo cierra el diálogo
            .show()
    }

    // DELETE: sus filas de t_completados se borran solas (onDelete = CASCADE)
    private fun eliminar() {
        lifecycleScope.launch(Dispatchers.IO) {
            db.getElementoDao().delete(elementoActual)
            launch(Dispatchers.Main) {
                volverALista(getString(R.string.elemento_eliminado, elementoActual.nombre))
            }
        }
    }

    // Retorno de resultados (UD3.2): devolvemos el mensaje a la lista
    // con putExtra + setResult(RESULT_OK) y cerramos la Ficha
    private fun volverALista(mensaje: String) {
        val datos = Intent()
        datos.putExtra("mensaje", mensaje)
        setResult(Activity.RESULT_OK, datos)
        finish()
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

    // Intent implícito (UD3.2): pedimos a la App de la cámara que haga una foto
    private fun abrirCamara() {
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        camaraLauncher.launch(intent)
    }

    // Intent implícito (UD3.2): ACTION_VIEW abre el enlace en el navegador o en la App de YouTube.
    // Un MAPA se abre igual: Intent(Intent.ACTION_VIEW, Uri.parse("geo:43.26271,-2.92528")) (Bilbao)
    private fun abrirEnlace() {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(etUrl.text.toString()))
        startActivity(intent)
    }
}
