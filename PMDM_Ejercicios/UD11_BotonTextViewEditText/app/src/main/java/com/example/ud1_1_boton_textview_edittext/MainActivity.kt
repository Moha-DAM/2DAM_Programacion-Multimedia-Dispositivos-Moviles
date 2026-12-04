package com.example.ud1_1_boton_textview_edittext

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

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

        val textView : TextView = findViewById(R.id.textView)
        val button : Button = findViewById(R.id.button)

        button.setOnClickListener{
            val textViewText = textView.text.toString()
            val textPulsar = getString(R.string.textPulsarBotton)
            val textHolaMondo = getString(R.string.textHolaMondo)

            if (textViewText == textHolaMondo){
                textView.text = textPulsar
            }else{
                textView.text = textHolaMondo
            }

            // textView.text = if (textViewText == textHolaMondo) textPulsar else textHolaMondo
        }

    }
}