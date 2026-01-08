package com.example.sudoku

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity

class Nombre : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_nombre)

        val btnempezar = findViewById<Button>(R.id.btnempezar)
        val btnvolver = findViewById<Button>(R.id.btnvolver)
        val ingrenombre = findViewById<EditText>(R.id.ingrenombre)

        val dificultad = intent.getStringExtra("dificultad")

        btnempezar.setOnClickListener {
            val nombre = ingrenombre.text.toString()
            if (nombre.isNotEmpty()) {
                val intent = Intent(this, Juego ::class.java)
                intent.putExtra("nombreJugador", nombre)
                intent.putExtra("dificultad", dificultad)
                startActivity(intent)
            } else {
                ingrenombre.error = "Introduce tu nombre"
            }
        }

        btnvolver.setOnClickListener {
            finish()
        }
    }
}
