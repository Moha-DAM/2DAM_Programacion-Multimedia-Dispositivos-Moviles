package com.example.ejercicio3_calculadora

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.ejercicio3_calculadora.operations.Operations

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

        val button0 : Button = findViewById(R.id.button0)
        val button1 : Button = findViewById(R.id.button1)
        val button2 : Button = findViewById(R.id.button2)
        val button3 : Button = findViewById(R.id.button3)
        val button4 : Button = findViewById(R.id.button4)
        val button5 : Button = findViewById(R.id.button5)
        val button6 : Button = findViewById(R.id.button6)
        val button7 : Button = findViewById(R.id.button7)
        val button8 : Button = findViewById(R.id.button8)
        val button9 : Button = findViewById(R.id.button9)
        val buttonSuma : Button = findViewById(R.id.buttonSuma)
        val buttonResta : Button = findViewById(R.id.buttonResta)
        val buttonIgual : Button = findViewById(R.id.buttonIgual)

        val textViewError : TextView = findViewById(R.id.textViewError)
        val textViewResultado : TextView = findViewById(R.id.textViewResultado)

        val operation = Operations()
        val buttons : Array<Button> = arrayOf(
            button0, button1, button2, button3, button4,
            button5, button6, button7, button8, button9,
            buttonSuma, buttonResta
        )

        var isFirstClickAfterResult : Boolean = false ;

        for (i in buttons.indices) {
            buttons[i].setOnClickListener {
                textViewError.visibility = View.INVISIBLE //cualquier click oculta el error

                if (isFirstClickAfterResult) {
                    textViewResultado.text = ""
                    isFirstClickAfterResult = false
                }

                textViewResultado.text = textViewResultado.text.toString() + buttons[i].text
              //textViewResultado.append(botonesNumericos[i].text)
            }
        }

        buttonIgual.setOnClickListener {
            textViewError.visibility = View.INVISIBLE //cualquier click oculta el error

            val operacionText = textViewResultado.text.toString().trim()

            try {
                val result = operation.doOperation(operacionText)

                if (result == null) {
                    textViewError.visibility = View.VISIBLE
                    textViewResultado.text = ""
                    isFirstClickAfterResult = false
                } else {
                    textViewResultado.text = result
                    isFirstClickAfterResult = true
                }
            } catch (e: Exception) {
                textViewError.visibility = View.VISIBLE
                textViewResultado.text = ""
                isFirstClickAfterResult = false
            }
        }

    }
}