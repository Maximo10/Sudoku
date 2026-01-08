package com.example.sudoku

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class Puntuacion : AppCompatActivity() {

    private val scores = mutableListOf<Score>()
    private lateinit var tvPodio: TextView
    private lateinit var btnFacil: Button
    private lateinit var btnNormal: Button
    private lateinit var btnDificil: Button
    private lateinit var btnVolver: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_puntuacion)

        tvPodio = findViewById(R.id.tvPodio)
        btnFacil = findViewById(R.id.btnFacil)
        btnNormal = findViewById(R.id.btnNormal)
        btnDificil = findViewById(R.id.btnDificil)
        btnVolver = findViewById(R.id.btnvolver)

        cargarPodioDesdeApi()

        // Botones para filtrar por dificultad
        btnFacil.setOnClickListener { mostrarPodio("facil") }
        btnNormal.setOnClickListener { mostrarPodio("normal") }
        btnDificil.setOnClickListener { mostrarPodio("dificil") }

        btnVolver.setOnClickListener { finish() }
    }

    private fun cargarPodioDesdeApi() {
        RetrofitClient.instance.obtenerPodio().enqueue(object : Callback<List<Score>> {
            override fun onResponse(call: Call<List<Score>>, response: Response<List<Score>>) {
                if (response.isSuccessful) {
                    scores.clear()
                    response.body()?.let { scores.addAll(it) }
                    // Mostrar por defecto el podio "facil"
                    mostrarPodio("facil")
                } else {
                    Toast.makeText(this@Puntuacion, "Error al cargar podio", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<List<Score>>, t: Throwable) {
                Toast.makeText(this@Puntuacion, "Error de red: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun mostrarPodio(nivel: String) {
        val podio = scores.filter { it.dificultad.equals(nivel, ignoreCase = true) }
            .sortedBy { it.tiempo }

        tvPodio.text = if (podio.isEmpty()) {
            "No hay puntuaciones aún para $nivel"
        } else {
            buildString {
                append("Podio ($nivel):\n")
                podio.forEachIndexed { index, score ->
                    append("${index + 1}. ${score.nombre} - ${score.tiempo}s\n")
                }
            }
        }
    }

    // Función para enviar una nueva puntuación al servidor
    fun enviarPuntuacion(nombre: String, dificultad: String, tiempo: Int) {
        val nueva = NuevaPuntuacion(nombre, dificultad, tiempo)
        RetrofitClient.instance.enviarPuntuacion(nueva).enqueue(object : Callback<NuevaPuntuacion> {
            override fun onResponse(call: Call<NuevaPuntuacion>, response: Response<NuevaPuntuacion>) {
                if (response.isSuccessful) {
                    Toast.makeText(this@Puntuacion, "Puntuación enviada correctamente", Toast.LENGTH_SHORT).show()
                    cargarPodioDesdeApi() // recargamos podio
                } else {
                    Toast.makeText(this@Puntuacion, "Error al enviar puntuación", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<NuevaPuntuacion>, t: Throwable) {
                Toast.makeText(this@Puntuacion, "Error de red: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}

