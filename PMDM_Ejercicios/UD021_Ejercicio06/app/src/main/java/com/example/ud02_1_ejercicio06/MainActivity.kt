package com.example.ud02_1_ejercicio06

import android.annotation.SuppressLint
import android.os.Bundle
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {
    @SuppressLint("UseCompatLoadingForDrawables")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val txtView : TextView = findViewById(R.id.txtView)
        val imageButton : ImageButton = findViewById(R.id.imageButton)
        val imageView : ImageView = findViewById(R.id.imageView)

        val txtLlamando = getString(R.string.txtLlamando)
        val txtFinLlamada = getString(R.string.txtFinLlamada)
        val iconTel =getDrawable(R.drawable.icontel)
        val iconTelLlamando = getDrawable(R.drawable.iconllamada)
        val fotoMedInicial = getDrawable(R.drawable.foto_profil_med)
        val fotoLlamandoMed = getDrawable(R.drawable.med)

        var llamando = false
        imageButton.setOnClickListener {
            if (!llamando) {
                txtView.text = txtLlamando
                imageButton.setImageDrawable(iconTelLlamando)
                imageView.setImageDrawable(fotoLlamandoMed)
                llamando = true
            }else {
                txtView.text = txtFinLlamada
                imageButton.setImageDrawable(iconTel)
                imageView.setImageDrawable(fotoMedInicial)
                llamando = false
            }
        }


    }
}