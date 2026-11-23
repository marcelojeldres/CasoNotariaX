package com.example.casonotariax

import com.example.casonotariax.repository.NotariaRepository
import com.example.casonotariax.viewmodel.InicioViewModel
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class InicioViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val repository: NotariaRepository = mockk(relaxed = true)
    private lateinit var viewModel: InicioViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        coEvery { repository.obtenerCatalogoTramitesRemoto() } returns emptyList()
        coEvery { repository.obtenerSedesRemoto() } returns emptyList()
        coEvery { repository.obtenerHistorialSolicitudes() } returns emptyList()
        viewModel = InicioViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `registrarUsuario autentica correctamente cuando los campos son validos`() = runTest {
        viewModel.registrarUsuario("marcelo@duocuc.cl", "123456", "Marcelo")
        advanceUntilIdle()

        val estado = viewModel.uiState.value
        assertTrue(estado.estaAutenticado)
        assertEquals("Marcelo", estado.nombreUsuario)
        assertEquals(null, estado.errorLogin)
    }

    @Test
    fun `registrarUsuario muestra error cuando faltan datos`() = runTest {
        viewModel.registrarUsuario("", "", "")
        advanceUntilIdle()

        val estado = viewModel.uiState.value
        assertFalse(estado.estaAutenticado)
        assertEquals("Por favor completa todos los campos.", estado.errorLogin)
    }
}