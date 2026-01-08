package com.example.sudoku

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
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
        // captura de los botones
        val btnnuevapartida= findViewById<Button>(R.id.btnnuevapartida);
        val btnpuntuacion= findViewById<Button>(R.id.btnpuntuacion);
        val btnsalir= findViewById<Button>(R.id.btnsalir);

        //Funcion boton nueva partida
        btnnuevapartida.setOnClickListener{
            val intent = Intent(this,Dificultad::class.java)
            startActivity(intent)
        }

        //Funcion boton Podios
        btnpuntuacion.setOnClickListener{
            val intent = Intent(this, Puntuacion::class.java)
            startActivity(intent)
        }

        //Funcion boton salir que cierra la app
        btnsalir.setOnClickListener{
            AlertDialog.Builder(this)
                .setTitle("Salir")
                .setMessage("¿Deseas salir de la aplicación?")
                .setPositiveButton("Sí") { _, _ -> finishAffinity() }
                .setNegativeButton("No", null)
                .show()
        }
    }
}
