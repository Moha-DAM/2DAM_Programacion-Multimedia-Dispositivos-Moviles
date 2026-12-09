package com.example.ud32_intentsimpl_agendatel

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.ContactsContract
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

// Ejercicio 19 – lee la agenda, la muestra en un RecyclerView
// y al pulsar un contacto abre el marcador (Intent implícito ACTION_DIAL)
class MainActivity : AppCompatActivity() {

    private lateinit var rvContactos: RecyclerView

    // Pedir el permiso al usuario: true si dice "Permitir"
    private val pedirPermiso = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido) {
            cargarContactos()
        } else {
            Toast.makeText(this, R.string.sin_permiso, Toast.LENGTH_LONG).show()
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

        rvContactos = findViewById(R.id.rvContactos)
        rvContactos.layoutManager = LinearLayoutManager(this)

        // ¿Ya tenemos permiso? Si no, lo pedimos
        val permiso = checkSelfPermission(Manifest.permission.READ_CONTACTS)
        if (permiso == PackageManager.PERMISSION_GRANTED) {
            cargarContactos()
        } else {
            pedirPermiso.launch(Manifest.permission.READ_CONTACTS)
        }
    }

    // Lee nombre y teléfono de la agenda y los pone en la lista
    private fun cargarContactos() {
        val contactos = mutableListOf<Contacto>()

        val cursor = contentResolver.query(
            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,         // teléfonos de la agenda
            arrayOf(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,  // columna 0
                ContactsContract.CommonDataKinds.Phone.NUMBER),           // columna 1
            null, null,
            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME + " ASC") // por nombre

        if (cursor != null) {
            while (cursor.moveToNext()) {        // fila a fila, como un cursor de MySQL
                val nombre = cursor.getString(0) ?: ""
                val telefono = cursor.getString(1) ?: ""
                contactos.add(Contacto(nombre, telefono))
            }
            cursor.close()
        }

        if (contactos.isEmpty()) {
            Toast.makeText(this, R.string.agenda_vacia, Toast.LENGTH_SHORT).show()
        }
        rvContactos.adapter = AdapterContacto(contactos)
    }
}
