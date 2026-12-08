package com.example.casonotariax.network

import com.example.casonotariax.model.SedeXanoDto
import com.example.casonotariax.model.SolicitudXanoDto
import com.example.casonotariax.model.TramiteXanoDto
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*

interface NotariaApiService {


    @GET("tramite")
    suspend fun obtenerTramites(): Response<List<TramiteXanoDto>>

    @GET("tramite/{id}")
    suspend fun obtenerTramitePorId(@Path("id") id: Int): Response<TramiteXanoDto>

    @GET("sede")
    suspend fun obtenerSedes(): Response<List<SedeXanoDto>>

    @GET("sede/{id}")
    suspend fun obtenerSedePorId(@Path("id") id: Int): Response<SedeXanoDto>

    @GET("solicitudf")
    suspend fun obtenerSolicitudes(): Response<List<SolicitudXanoDto>>

    @POST("solicitudf")
    suspend fun crearSolicitud(@Body solicitud: SolicitudXanoDto): Response<SolicitudXanoDto>

    @PATCH("solicitudf/{id}")
    suspend fun actualizarSolicitud(
        @Path("id") id: Int,
        @Body solicitud: SolicitudXanoDto
    ): Response<SolicitudXanoDto>

    @DELETE("solicitudf/{id}")
    suspend fun eliminarSolicitud(@Path("id") id: Int): Response<Unit>
    }

object RetrofitClient {
    private const val BASE_URL = "https://x8ki-letl-twmt.n7.xano.io/api:sVx12MDC/"

    val apiService: NotariaApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(NotariaApiService::class.java)
    }
}