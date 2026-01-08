package com.example.sudoku

data class Puntuaciones(
    val id: String,
    val nombre: String,
    val dificultad: String,
    val tiempo: Int
)

data class NuevaPuntuacion(
    val nombre: String,
    val dificultad: String,
    val tiempo: Int
)

