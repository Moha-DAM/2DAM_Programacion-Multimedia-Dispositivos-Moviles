package com.example.ud24_ejercicio_adapterlist

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {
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
        //Crear la lista y cargar al menos 5 usuarios
        val usuarios = mutableListOf<Usuario>()
        usuarios.add(Usuario("Ana", "García", 25))
        usuarios.add(Usuario("Jon", "Etxeberria", 17))
        usuarios.add(Usuario("Laura", "Martín", 34))
        usuarios.add(Usuario("Mikel", "Uriarte", 15))
        usuarios.add(Usuario("Sara", "López", 19))

        // Unimos lista + adapter + RecyclerView
        val adapter = AdapterUsuario(usuarios)
        rvUsuarios.layoutManager = LinearLayoutManager(this)   // filas una debajo de otra
        rvUsuarios.adapter = adapter

    }
}