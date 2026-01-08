package com.example.sudoku

import kotlin.random.Random

class GeneradorSudoku {

    companion object {
        const val tamaño = 9
        const val sub_tamaño = 3
    }

    // Tablero actual
    var tablero = Array(tamaño) { IntArray(tamaño) }

    // Genera un tablero completo usando backtracking
    fun generarTablero() {
        // Inicializar a 0
        for (i in 0 until tamaño) {
            for (j in 0 until tamaño) {
                tablero[i][j] = 0
            }
        }

        // Llamar al backtracking
        if (!resolverConRetroceso()) {
            println("Error: no se pudo generar un tablero completo.")
        }
    }

    // Función recursiva de backtracking
    private fun resolverConRetroceso(): Boolean {
        for (fila in 0 until tamaño) {
            for (col in 0 until tamaño) {
                if (tablero[fila][col] == 0) {
                    val usados = BooleanArray(10) // 1..9
                    for (intento in 0 until 9) {
                        val num = elegirNumeroAleatorioNoUsado(usados)
                        if (num == -1) break // todos usados
                        usados[num] = true

                        if (esMovimientoValido(fila, col, num)) {
                            tablero[fila][col] = num
                            if (resolverConRetroceso()) return true
                            tablero[fila][col] = 0 // retroceder
                        }
                    }
                    return false // ningún número válido
                }
            }
        }
        return true // tablero completo
    }

    // Elegir un número aleatorio no usado
    private fun elegirNumeroAleatorioNoUsado(usados: BooleanArray): Int {
        val disponibles = (1..9).filter { !usados[it] }
        if (disponibles.isEmpty()) return -1
        return disponibles.random()
    }

    // Comprobar si se puede colocar un número en la celda
    private fun esMovimientoValido(fila: Int, col: Int, num: Int): Boolean {
        for (i in 0 until tamaño) {
            if (tablero[fila][i] == num || tablero[i][col] == num) return false
        }

        val inicioFila = fila - fila % sub_tamaño
        val inicioCol = col - col % sub_tamaño
        for (i in 0 until sub_tamaño) {
            for (j in 0 until sub_tamaño) {
                if (tablero[inicioFila + i][inicioCol + j] == num) return false
            }
        }

        return true
    }

    // Ocultar casillas aleatorias según dificultad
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

    // Para depurar: imprimir tablero en consola
    fun imprimirTablero() {
        for (i in 0 until tamaño) {
            if (i > 0 && i % sub_tamaño == 0) println("---------------------")
            for (j in 0 until tamaño) {
                if (j > 0 && j % sub_tamaño == 0) print("| ")
                print("${tablero[i][j]} ")
            }
            println()
        }
    }
}
