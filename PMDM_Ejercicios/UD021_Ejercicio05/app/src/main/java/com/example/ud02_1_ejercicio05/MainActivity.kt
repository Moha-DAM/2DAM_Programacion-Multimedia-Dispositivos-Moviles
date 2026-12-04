package com.example.ud02_1_ejercicio05

import android.annotation.SuppressLint
import android.os.Bundle
import android.widget.CheckBox
import android.widget.RadioButton
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {
    @SuppressLint("SetTextI18n")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        val txtTypeVideoJ : TextView = findViewById(R.id.textViewVideoJ)

        val rbtnFallout4 : RadioButton = findViewById(R.id.rbtnFallout4)
        val rbtnLeageOfLegends : RadioButton = findViewById(R.id.rbtnLeageOfLegends)
        val rbtnFortnite : RadioButton = findViewById(R.id.rbtnFortnite)
        val rbtnTeamFortress2 : RadioButton = findViewById(R.id.rbtnTeamFortress2)

        val cbxquestionGusta : CheckBox = findViewById(R.id.checkBox)

        val txtAnswerTypeVideoJ = getString(R.string.txt_answerTypeVideoJ)
        val txtMsjMolan = getString(R.string.txt_msjMolan)
        val txtMsjNoMolan = getString(R.string.txt_msjNoMolan)

        val rdBotones : Array<RadioButton> = arrayOf(
            rbtnFallout4, rbtnLeageOfLegends, rbtnFortnite, rbtnTeamFortress2
        )

            for (rdb in rdBotones) {
                rdb.setOnClickListener {
                    txtTypeVideoJ.text = txtAnswerTypeVideoJ +" "+ rdb.text.toString()
                }
            }

        cbxquestionGusta.setOnClickListener {
            if (cbxquestionGusta.isChecked) {
                txtTypeVideoJ.text = txtMsjMolan
            }else{
                txtTypeVideoJ.text = txtMsjNoMolan
            }
        }

    }
}