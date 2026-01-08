package com.example.sudoku


import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class Dificultad  : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dificultad)

        val btnFacil = findViewById<Button>(R.id.btnFacil)
        val btnNormal = findViewById<Button>(R.id.btnNormal)
        val btnDificil = findViewById<Button>(R.id.btnDificil)
        val btnvolver = findViewById<Button>(R.id.btnvolver)

        btnFacil.setOnClickListener {
            val intent = Intent(this, Nombre::class.java)
            intent.putExtra("dificultad", "Fácil")
            startActivity(intent)
        }

        btnNormal.setOnClickListener {
            val intent = Intent(this, Nombre ::class.java)
            intent.putExtra("dificultad", "Normal")
            startActivity(intent)
        }

        btnDificil.setOnClickListener {
            val intent = Intent(this, Nombre ::class.java)
            intent.putExtra("dificultad", "Difícil")
            startActivity(intent)
        }
        btnvolver.setOnClickListener {
            finish()
        }
    }
}
