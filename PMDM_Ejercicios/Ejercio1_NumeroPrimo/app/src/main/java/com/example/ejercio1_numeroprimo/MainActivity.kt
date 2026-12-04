package com.example.ejercio1_numeroprimo

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.ejercio1_numeroprimo.operations.Operations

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
        val editText : EditText = findViewById(R.id.editTextNumero)
        val button : Button = findViewById(R.id.button)

        val textBtnComprobar = getString(R.string.btn_Comprobar)
        val textBtnReiniciar = getString(R.string.btn_Reiniciar)
        val textViewTxtIntroNum = getString(R.string.text_PedirNumero)
        val textViewTxtEsPrimo = getString(R.string.text_NumeroPrimo)
        val textViewTxtNoPrimo = getString(R.string.text_NumeroNoPrimo)

        val operation = Operations();

        button.setOnClickListener {
            val textBtn = button.text.toString()

            if (textBtn == textBtnComprobar) {
                try {
                    val numero = editText.text.toString().toInt();
                    val primo = operation.esPrimo(numero)

                    if (!primo) {
                        textView.text = textViewTxtNoPrimo
                        button.text = textBtnReiniciar
                    } else {
                        textView.text = textViewTxtEsPrimo
                        button.text = textBtnReiniciar
                    }
                }catch (e : Exception ) {
                    textView.text = textViewTxtNoPrimo
                    button.text = textBtnReiniciar
                }

            }else{
                textView.text = textViewTxtIntroNum
                button.text = textBtnComprobar
                editText.text.clear()
            }

        }
    }
}
