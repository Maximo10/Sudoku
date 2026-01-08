package com.example.sudoku

import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface ApiServices {

    @GET("api/podio")
    fun obtenerPodio(): Call<List<Score>>

    @POST("api/podio")
    fun enviarPuntuacion(@Body nueva: NuevaPuntuacion): Call<NuevaPuntuacion>
}
