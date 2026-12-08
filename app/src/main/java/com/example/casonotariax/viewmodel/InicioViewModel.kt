package com.example.casonotariax.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.casonotariax.model.*
import com.example.casonotariax.repository.NotariaRepository
import com.example.casonotariax.repository.SesionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class InicioUiState(
    val metricas: List<Metrica> = emptyList(),
    val accesosRapidos: List<AccesoRapido> = emptyList(),
    val catalogoTramites: List<TramiteItem> = emptyList(),
    val caracteristicasNosotros: List<CaracteristicaNosotros> = emptyList(),
    val sedes: List<SedeItem> = emptyList(),
    val historialSolicitudes: List<SolicitudXanoDto> = emptyList(),
    val cargandoHistorial: Boolean = false,
    val estaAutenticado: Boolean = false,
    val correoUsuario: String = "",
    val esModoRegistro: Boolean = false,
    val nombreUsuario: String = "",
    val errorLogin: String? = null,
    val tramiteSeleccionado: TramiteItem? = null,
    val mostrarDetalleTramite: Boolean = false,
    val mostrarHistorial: Boolean = false,
    val llamadaSolicitada: Boolean = false,
    val mensajeLlamada: String = "Te llamamos sin costo",
    val pestañaSeleccionada: Int = 0
)

class InicioViewModel(
    private val repository: NotariaRepository,
    private val sesionRepository: SesionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(InicioUiState())
    val uiState: StateFlow<InicioUiState> = _uiState.asStateFlow()

    init {
        restaurarSesion()
        cargarDatos()
    }

    private fun restaurarSesion() {
        viewModelScope.launch {
            val usuario = sesionRepository.obtenerSesionActiva()
            if (usuario != null) {
                _uiState.update {
                    it.copy(
                        estaAutenticado = true,
                        correoUsuario = usuario.correo,
                        nombreUsuario = usuario.nombre,
                        errorLogin = null
                    )
                }
            }
        }
    }

    fun cargarDatos() {
        viewModelScope.launch {
            val tramites = repository.obtenerCatalogoTramitesRemoto()
            val sedes = repository.obtenerSedesRemoto()

            _uiState.update {
                it.copy(
                    metricas = repository.obtenerMetricas(),
                    accesosRapidos = repository.obtenerAccesosRapidos(),
                    catalogoTramites = tramites,
                    caracteristicasNosotros = repository.obtenerCaracteristicasNosotros(),
                    sedes = sedes
                )
            }
            refrescarHistorial()
        }
    }

    fun refrescarHistorial() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargandoHistorial = true) }
            val solicitudes = repository.obtenerHistorialSolicitudes()
            _uiState.update {
                it.copy(
                    historialSolicitudes = solicitudes,
                    cargandoHistorial = false
                )
            }
        }
    }

    fun seleccionarPestaña(indice: Int) {
        _uiState.update {
            it.copy(
                pestañaSeleccionada = indice,
                mostrarHistorial = if (indice == 4) it.mostrarHistorial else false
            )
        }
    }

    fun onSolicitarLlamadaClick() {
        viewModelScope.launch {
            val correo = _uiState.value.correoUsuario
            repository.enviarSolicitudRemota(correo, "Solicitud de Llamada Asesor")
            _uiState.update {
                it.copy(
                    llamadaSolicitada = true,
                    mensajeLlamada = "Te llamaremos a la brevedad"
                )
            }
        }
    }

    fun seleccionarTramiteParaDetalle(tramite: TramiteItem) {
        _uiState.update {
            it.copy(
                tramiteSeleccionado = tramite,
                mostrarDetalleTramite = true
            )
        }
    }

    fun volverAListaTramites() {
        _uiState.update {
            it.copy(
                tramiteSeleccionado = null,
                mostrarDetalleTramite = false
            )
        }
    }

    fun solicitarDocumentoActual(): Boolean {
        val estadoActual = _uiState.value
        val nombreTramite = estadoActual.tramiteSeleccionado?.titulo ?: "Trámite Notarial"
        val correo = estadoActual.correoUsuario

        viewModelScope.launch {
            repository.enviarSolicitudRemota(correo, nombreTramite)
            val nuevasSolicitudes = repository.obtenerHistorialSolicitudes()
            _uiState.update {
                it.copy(
                    historialSolicitudes = nuevasSolicitudes,
                    mensajeLlamada = "¡Trámite '$nombreTramite' registrado!",
                    mostrarDetalleTramite = false
                )
            }
        }
        return true
    }

    fun cambiarModoRegistro(esRegistro: Boolean) {
        _uiState.update { it.copy(esModoRegistro = esRegistro, errorLogin = null) }
    }

    fun registrarUsuario(correo: String, pass: String, nombre: String) {
        if (correo.isBlank() || pass.isBlank() || nombre.isBlank()) {
            _uiState.update { it.copy(errorLogin = "Por favor completa todos los campos.") }
            return
        }

        viewModelScope.launch {
            val usuario = sesionRepository.registrarUsuario(correo, nombre, pass)
            if (usuario == null) {
                _uiState.update {
                    it.copy(errorLogin = "Este correo ya está registrado. Inicia sesión.")
                }
            } else {
                _uiState.update {
                    it.copy(
                        estaAutenticado = true,
                        correoUsuario = usuario.correo,
                        nombreUsuario = usuario.nombre,
                        esModoRegistro = false,
                        errorLogin = null
                    )
                }
                refrescarHistorial()
            }
        }
    }

    fun iniciarSesion(correo: String, pass: String) {
        if (correo.isBlank() || pass.isBlank()) {
            _uiState.update { it.copy(errorLogin = "Ingresa correo y contraseña") }
            return
        }

        viewModelScope.launch {
            val usuario = sesionRepository.validarCredenciales(correo, pass)
            if (usuario == null) {
                _uiState.update {
                    it.copy(errorLogin = "Correo o contraseña incorrectos.")
                }
            } else {
                sesionRepository.guardarSesion(usuario.correo)
                _uiState.update {
                    it.copy(
                        estaAutenticado = true,
                        correoUsuario = usuario.correo,
                        nombreUsuario = usuario.nombre,
                        esModoRegistro = false,
                        errorLogin = null
                    )
                }
                refrescarHistorial()
            }
        }
    }

    fun cerrarSesion() {
        viewModelScope.launch {
            sesionRepository.cerrarSesion()
        }
        _uiState.update {
            it.copy(
                estaAutenticado = false,
                correoUsuario = "",
                nombreUsuario = "",
                esModoRegistro = false,
                mostrarHistorial = false,
                historialSolicitudes = emptyList()
            )
        }
    }

    fun abrirHistorial() {
        _uiState.update { it.copy(mostrarHistorial = true) }
        refrescarHistorial()
    }

    fun cerrarHistorial() {
        _uiState.update { it.copy(mostrarHistorial = false) }
    }

    companion object {
        fun factory(
            repository: NotariaRepository,
            sesionRepository: SesionRepository
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer { InicioViewModel(repository, sesionRepository) }
        }
    }
}
