package com.example.casonotariax

import com.example.casonotariax.repository.NotariaRepository
import com.example.casonotariax.repository.SesionRepository
import com.example.casonotariax.repository.UsuarioLocal
import com.example.casonotariax.util.PasswordHasher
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
    private val sesionRepository = FakeSesionRepository()
    private lateinit var viewModel: InicioViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        coEvery { repository.obtenerCatalogoTramitesRemoto() } returns emptyList()
        coEvery { repository.obtenerSedesRemoto() } returns emptyList()
        coEvery { repository.obtenerHistorialSolicitudes() } returns emptyList()
        viewModel = InicioViewModel(repository, sesionRepository)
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
        assertEquals("marcelo@duocuc.cl", estado.correoUsuario)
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

    @Test
    fun `registrarUsuario rechaza un correo ya registrado`() = runTest {
        viewModel.registrarUsuario("ana@duocuc.cl", "clave123", "Ana")
        advanceUntilIdle()

        viewModel.registrarUsuario("ana@duocuc.cl", "otraClave", "Ana")
        advanceUntilIdle()

        assertEquals("Este correo ya está registrado. Inicia sesión.", viewModel.uiState.value.errorLogin)
    }

    @Test
    fun `iniciarSesion falla con una contrasena incorrecta`() = runTest {
        viewModel.registrarUsuario("ana@duocuc.cl", "clave123", "Ana")
        advanceUntilIdle()
        viewModel.cerrarSesion()
        advanceUntilIdle()

        viewModel.iniciarSesion("ana@duocuc.cl", "incorrecta")
        advanceUntilIdle()

        val estado = viewModel.uiState.value
        assertFalse(estado.estaAutenticado)
        assertEquals("Correo o contraseña incorrectos.", estado.errorLogin)
    }

    @Test
    fun `iniciarSesion funciona con la contrasena correcta`() = runTest {
        viewModel.registrarUsuario("ana@duocuc.cl", "clave123", "Ana")
        advanceUntilIdle()
        viewModel.cerrarSesion()
        advanceUntilIdle()

        viewModel.iniciarSesion("ana@duocuc.cl", "clave123")
        advanceUntilIdle()

        val estado = viewModel.uiState.value
        assertTrue(estado.estaAutenticado)
        assertEquals("Ana", estado.nombreUsuario)
    }

    @Test
    fun `la sesion se restaura al recrear el viewmodel`() = runTest {
        viewModel.registrarUsuario("ana@duocuc.cl", "clave123", "Ana")
        advanceUntilIdle()

        val nuevoViewModel = InicioViewModel(repository, sesionRepository)
        advanceUntilIdle()

        val estado = nuevoViewModel.uiState.value
        assertTrue(estado.estaAutenticado)
        assertEquals("ana@duocuc.cl", estado.correoUsuario)
        assertEquals("Ana", estado.nombreUsuario)
    }

    @Test
    fun `cerrarSesion limpia la sesion persistida`() = runTest {
        viewModel.registrarUsuario("ana@duocuc.cl", "clave123", "Ana")
        advanceUntilIdle()

        viewModel.cerrarSesion()
        advanceUntilIdle()

        val nuevoViewModel = InicioViewModel(repository, sesionRepository)
        advanceUntilIdle()

        assertFalse(nuevoViewModel.uiState.value.estaAutenticado)
    }
}

private class FakeSesionRepository : SesionRepository {

    private val usuarios = linkedMapOf<String, UsuarioLocal>()
    private var sesionActiva: String? = null

    override suspend fun registrarUsuario(correo: String, nombre: String, password: String): UsuarioLocal? {
        val clave = correo.trim().lowercase()
        if (usuarios.containsKey(clave)) return null

        val salt = PasswordHasher.generarSalt()
        val usuario = UsuarioLocal(
            correo = clave,
            nombre = nombre.trim(),
            salt = salt,
            passwordHash = PasswordHasher.hash(password, salt)
        )
        usuarios[clave] = usuario
        sesionActiva = clave
        return usuario
    }

    override suspend fun validarCredenciales(correo: String, password: String): UsuarioLocal? {
        val usuario = usuarios[correo.trim().lowercase()] ?: return null
        val hash = PasswordHasher.hash(password, usuario.salt)
        return if (PasswordHasher.coinciden(hash, usuario.passwordHash)) usuario else null
    }

    override suspend fun usuarioPorCorreo(correo: String): UsuarioLocal? =
        usuarios[correo.trim().lowercase()]

    override suspend fun guardarSesion(correo: String) {
        sesionActiva = correo.trim().lowercase()
    }

    override suspend fun obtenerSesionActiva(): UsuarioLocal? =
        sesionActiva?.let { usuarios[it] }

    override suspend fun cerrarSesion() {
        sesionActiva = null
    }
}
