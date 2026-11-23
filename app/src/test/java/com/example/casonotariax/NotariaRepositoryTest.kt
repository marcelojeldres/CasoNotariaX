package com.example.casonotariax

import com.example.casonotariax.model.TramiteXanoDto
import com.example.casonotariax.network.NotariaApiService
import com.example.casonotariax.repository.NotariaRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response

class NotariaRepositoryTest {

    private val apiService: NotariaApiService = mockk()
    private val repository = NotariaRepository(apiService)

    @Test
    fun `obtenerCatalogoTramitesRemoto mapea correctamente los tramites desde Xano`() = runTest {
        val listaXano = listOf(
            TramiteXanoDto(
                id = 1,
                codigo = "poder",
                titulo = "Poder notarial",
                descripcion = "Representación legal",
                descripcionDetallada = "Detalle completo",
                precio = "$7.000 clp",
                tiempoEntrega = "24-48 h"
            )
        )
        coEvery { apiService.obtenerTramites() } returns Response.success(listaXano)

        val resultado = repository.obtenerCatalogoTramitesRemoto()

        assertEquals(1, resultado.size)
        assertEquals("Poder notarial", resultado[0].titulo)
        assertEquals("$7.000 clp", resultado[0].precio)
    }

    @Test
    fun `enviarSolicitudRemota retorna true cuando el POST en Xano es exitoso`() = runTest {
        coEvery { apiService.crearSolicitud(any()) } returns Response.success(mockk())


        val exito = repository.enviarSolicitudRemota("cliente@duocuc.cl", "Poder notarial")

        assertTrue(exito)
    }
}