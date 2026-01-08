package com.example.sudoku

import android.graphics.Color
import android.os.Bundle
import android.os.CountDownTimer
import android.view.Gravity
import android.widget.Button
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import kotlin.random.Random

class Juego : AppCompatActivity() {

    private lateinit var gridBoard: GridLayout
    private lateinit var numerosLayout: LinearLayout
    private lateinit var btnPista: Button
    private lateinit var btnRendirse: Button
    private lateinit var btnComprobar: Button
    private lateinit var tvJugador: TextView
    private lateinit var tvDificultad: TextView
    private lateinit var tvTemporizador: TextView

    private var selectedRow = -1
    private var selectedCol = -1

    private lateinit var generador: GeneradorSudoku
    private lateinit var tablero: Array<IntArray>

    private var dificultad = "facil"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_juego)

        // Obtener referencias
        gridBoard = findViewById(R.id.tableBoard)
        numerosLayout = findViewById(R.id.numeros)
        btnPista = findViewById(R.id.btnPista)
        btnRendirse = findViewById(R.id.btnRendirse)
        btnComprobar = findViewById(R.id.btnComprobar)
        tvJugador = findViewById(R.id.nom_jugador)
        tvDificultad = findViewById(R.id.nivel_dificultad)
        tvTemporizador = findViewById(R.id.temporizador)

        val nombreJugador = intent.getStringExtra("nombreJugador") ?: "Jugador"
        dificultad = intent.getStringExtra("dificultad")?.lowercase() ?: "facil"

        tvJugador.text = "Jugador: $nombreJugador"
        tvDificultad.text = "Dificultad: $dificultad"

        // Generar Sudoku
        generador = GeneradorSudoku()
        generador.generarTablero()
        val ocultar = when (dificultad) {
            "facil" -> 30
            "normal" -> 40
            "dificil" -> 50
            else -> 30
        }
        generador.ocultarCasillas(ocultar)
        tablero = generador.tablero

        crearTablero()
        configurarBotonesNumeros()

        // Botones de acción
        btnPista.setOnClickListener { darPista() }
        btnRendirse.setOnClickListener { finish() }
        btnComprobar.setOnClickListener { comprobarTablero() }

        iniciarTemporizador()
    }

    // --- TABLERO ---
    private fun crearTablero() {
        gridBoard.removeAllViews()
        gridBoard.rowCount = 9
        gridBoard.columnCount = 9

        for (r in 0 until 9) {
            for (c in 0 until 9) {
                val celda = TextView(this)
                val valor = tablero[r][c]
                celda.apply {
                    text = if (valor != 0) valor.toString() else ""
                    textSize = 18f
                    gravity = Gravity.CENTER
                    setBackgroundColor(Color.parseColor("#EEEEEE"))
                    setTextColor(Color.BLACK)
                    setPadding(2, 2, 2, 2)
                    setOnClickListener {
                        seleccionarCelda(r, c)
                    }
                }
                val params = GridLayout.LayoutParams().apply {
                    width = 0
                    height = 0
                    rowSpec = GridLayout.spec(r, 1f)
                    columnSpec = GridLayout.spec(c, 1f)
                    setMargins(1, 1, 1, 1)
                }
                gridBoard.addView(celda, params)
            }
        }
    }

    private fun seleccionarCelda(r: Int, c: Int) {
        selectedRow = r
        selectedCol = c
        actualizarTablero()
    }

    private fun actualizarTablero() {
        for (i in 0 until gridBoard.childCount) {
            val celda = gridBoard.getChildAt(i) as TextView
            val r = i / 9
            val c = i % 9
            val valor = tablero[r][c]
            celda.text = if (valor != 0) valor.toString() else ""
            celda.setBackgroundColor(if (r == selectedRow && c == selectedCol) Color.parseColor("#ADD8E6") else Color.parseColor("#EEEEEE"))
        }
    }

    // --- BOTONES NÚMEROS ---
    private fun configurarBotonesNumeros() {
        val botones = listOf(
            R.id.btnNum1, R.id.btnNum2, R.id.btnNum3,
            R.id.btnNum4, R.id.btnNum5, R.id.btnNum6,
            R.id.btnNum7, R.id.btnNum8, R.id.btnNum9
        )
        for ((i, id) in botones.withIndex()) {
            findViewById<Button>(id).setOnClickListener {
                ponerNumeroEnCeldaSeleccionada(i + 1)
            }
        }
    }

    private fun ponerNumeroEnCeldaSeleccionada(num: Int) {
        if (selectedRow != -1 && selectedCol != -1) {
            // Solo permitimos cambiar si no es una celda original del tablero
            if (!esCeldaOriginal(selectedRow, selectedCol)) {
                tablero[selectedRow][selectedCol] = num
                actualizarTablero()
            }
        }
    }

    // Función que devuelve true si la celda tiene un número inicial del Sudoku
    private fun esCeldaOriginal(r: Int, c: Int): Boolean {
        return generador.solucionCompleta()[r][c] == tablero[r][c] && tablero[r][c] != 0
    }

    // --- PISTA ---
    private fun darPista() {
        if (selectedRow != -1 && selectedCol != -1) {
            val solucion = generador.solucionCompleta()
            tablero[selectedRow][selectedCol] = solucion[selectedRow][selectedCol]
            actualizarTablero()
        } else {
            Toast.makeText(this, "Selecciona una celda primero", Toast.LENGTH_SHORT).show()
        }
    }

    // --- COMPROBAR ---
    private fun comprobarTablero() {
        val solucion = generador.solucionCompleta()
        var correctas = 0
        for (r in 0 until 9) {
            for (c in 0 until 9) {
                if (tablero[r][c] == solucion[r][c]) correctas++
            }
        }
        if (correctas == 81) {
            Toast.makeText(this, "¡Felicidades! Sudoku completado.", Toast.LENGTH_LONG).show()
        } else {
            Toast.makeText(this, "Aún hay errores o celdas vacías.", Toast.LENGTH_SHORT).show()
        }
    }

    // --- TEMPORIZADOR ---
    private fun iniciarTemporizador() {
        val timer = object : CountDownTimer(3600000, 1000) { // 1 hora
            var segundos = 0
            override fun onTick(millisUntilFinished: Long) {
                segundos++
                val min = segundos / 60
                val seg = segundos % 60
                tvTemporizador.text = String.format("%02d:%02d", min, seg)
            }
            override fun onFinish() {}
        }
        timer.start()
    }

    // --- GENERADOR SUDOKU ---
    inner class GeneradorSudoku {
        val tamaño = 9
        val sub_tamaño = 3
        val tablero = Array(tamaño) { IntArray(tamaño) }

        fun generarTablero() {
            for (i in 0 until tamaño) for (j in 0 until tamaño) tablero[i][j] = 0
            resolverConRetroceso()
        }

        private fun resolverConRetroceso(): Boolean {
            for (fila in 0 until tamaño) {
                for (col in 0 until tamaño) {
                    if (tablero[fila][col] == 0) {
                        val usados = BooleanArray(10)
                        for (intento in 0 until 9) {
                            val num = elegirNumeroAleatorioNoUsado(usados)
                            if (num == -1) break
                            usados[num] = true
                            if (esMovimientoValido(fila, col, num)) {
                                tablero[fila][col] = num
                                if (resolverConRetroceso()) return true
                                tablero[fila][col] = 0
                            }
                        }
                        return false
                    }
                }
            }
            return true
        }

        private fun elegirNumeroAleatorioNoUsado(usados: BooleanArray): Int {
            val disponibles = (1..9).filter { !usados[it] }
            if (disponibles.isEmpty()) return -1
            return disponibles.random()
        }

        private fun esMovimientoValido(fila: Int, col: Int, num: Int): Boolean {
            for (i in 0 until tamaño) if (tablero[fila][i] == num || tablero[i][col] == num) return false
            val inicioFila = fila - fila % sub_tamaño
            val inicioCol = col - col % sub_tamaño
            for (i in 0 until sub_tamaño) for (j in 0 until sub_tamaño) if (tablero[inicioFila + i][inicioCol + j] == num) return false
            return true
        }

        fun ocultarCasillas(n: Int) {
            var ocultas = 0
            while (ocultas < n) {
                val i = Random.nextInt(0, tamaño)
                val j = Random.nextInt(0, tamaño)
                if (tablero[i][j] != 0) {
                    tablero[i][j] = 0
                    ocultas++
                }
            }
        }

        fun solucionCompleta(): Array<IntArray> {
            val copia = Array(tamaño) { IntArray(tamaño) }
            for (i in 0 until tamaño) for (j in 0 until tamaño) copia[i][j] = tablero[i][j]
            val back = GeneradorSudoku()
            for (i in 0 until tamaño) for (j in 0 until tamaño) back.tablero[i][j] = copia[i][j]
            back.resolverConRetroceso()
            return back.tablero
        }
    }


}
