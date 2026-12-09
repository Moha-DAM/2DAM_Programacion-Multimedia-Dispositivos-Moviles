package com.example.ud24_ejercicio_adapterlist1

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {

    // Ej. 12: la lista, el adapter y los campos pasan a ser atributos de la clase,
    // porque los usan las funciones de los 3 botones
    //Los cambios se hacen en la memoria del móvil. Al pulsar Nuevo, Borrar o Modificar(El código no cambia nunca)
    private val usuarios = mutableListOf<Usuario>()
    private lateinit var adapter: AdapterUsuario
    private lateinit var etNombre: EditText
    private lateinit var etApellido: EditText
    private lateinit var etEdad: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val rvUsuarios = findViewById<RecyclerView>(R.id.rvUsuarios)
        // Ej. 12: campos y botones
        etNombre = findViewById(R.id.etNombre)
        etApellido = findViewById(R.id.etApellido)
        etEdad = findViewById(R.id.etEdad)
        val btnNuevo = findViewById<Button>(R.id.btnNuevo)
        val btnBorrar = findViewById<Button>(R.id.btnBorrar)
        val btnModificar = findViewById<Button>(R.id.btnModificar)

        usuarios.add(Usuario("Ana", "García", 25))
        usuarios.add(Usuario("Jon", "Etxeberria", 17))
        usuarios.add(Usuario("Laura", "Martín", 34))
        usuarios.add(Usuario("Mikel", "Uriarte", 15))
        usuarios.add(Usuario("Sara", "López", 19))

        // Unimos lista + adapter + RecyclerView
        adapter = AdapterUsuario(usuarios)
        rvUsuarios.layoutManager = LinearLayoutManager(this)   // filas una debajo de otra
        rvUsuarios.adapter = adapter

        // Ej. 12: cada botón llama a su función
        btnNuevo.setOnClickListener { nuevoUsuario() }
        btnBorrar.setOnClickListener { borrarUsuario() }
        btnModificar.setOnClickListener { modificarUsuario() }
    }

    // NUEVO: añade un usuario al final de la lista
    private fun nuevoUsuario() {
        val nombre = etNombre.text.toString().trim()
        val apellido = etApellido.text.toString().trim()
        val edad = etEdad.text.toString().toIntOrNull()   // null si está vacío
        if (nombre.isEmpty() || apellido.isEmpty() || edad == null) {
            Toast.makeText(this, R.string.error_nuevo, Toast.LENGTH_SHORT).show()
            return
        }
        usuarios.add(Usuario(nombre, apellido, edad))
        // Avisamos al adapter: "hay una fila nueva en la última posición"
        adapter.notifyItemInserted(usuarios.size - 1)
        limpiarCampos()
        Toast.makeText(this, R.string.usuario_anadido, Toast.LENGTH_SHORT).show()
    }

    // BORRAR: busca el usuario por nombre y lo quita de la lista
    private fun borrarUsuario() {
        val nombre = etNombre.text.toString().trim()
        if (nombre.isEmpty()) {
            Toast.makeText(this, R.string.error_borrar, Toast.LENGTH_SHORT).show()
            return
        }
        val posicion = buscarPorNombre(nombre)
        if (posicion == -1) {
            Toast.makeText(this, R.string.no_encontrado, Toast.LENGTH_SHORT).show()
            return
        }
        usuarios.removeAt(posicion)
        // Avisamos al adapter: "la fila de esta posición ya no existe"
        adapter.notifyItemRemoved(posicion)
        limpiarCampos()
        Toast.makeText(this, R.string.usuario_borrado, Toast.LENGTH_SHORT).show()
    }

    // MODIFICAR: busca el usuario por nombre y le cambia la edad
    private fun modificarUsuario() {
        val nombre = etNombre.text.toString().trim()
        val edad = etEdad.text.toString().toIntOrNull()
        if (nombre.isEmpty() || edad == null) {
            Toast.makeText(this, R.string.error_modificar, Toast.LENGTH_SHORT).show()
            return
        }
        val posicion = buscarPorNombre(nombre)
        if (posicion == -1) {
            Toast.makeText(this, R.string.no_encontrado, Toast.LENGTH_SHORT).show()
            return
        }
        usuarios[posicion].edad = edad
        // Avisamos al adapter: "vuelve a pintar la fila de esta posición"
        adapter.notifyItemChanged(posicion)
        limpiarCampos()
        Toast.makeText(this, R.string.usuario_modificado, Toast.LENGTH_SHORT).show()
    }

    // Devuelve la posición del primer usuario con ese nombre, o -1 si no hay ninguno.
    // ignoreCase = true: da igual mayúsculas o minúsculas ("ana" encuentra a "Ana")
    private fun buscarPorNombre(nombre: String): Int {
        for (i in usuarios.indices) {
            if (usuarios[i].nombre.equals(nombre, ignoreCase = true)) {
                return i
            }
        }
        return -1
    }

    // Deja los 3 campos vacíos después de cada operación
    private fun limpiarCampos() {
        etNombre.setText("")
        etApellido.setText("")
        etEdad.setText("")
    }
}