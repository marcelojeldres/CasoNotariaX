package com.example.casonotariax.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.casonotariax.model.*
import com.example.casonotariax.repository.NotariaRepository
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
    val estaAutenticado: Boolean = false,
    val correoUsuario: String = "",
    val esModoRegistro: Boolean = false,
    val nombreUsuario: String = "",
    val correosRegistrados: List<String> = listOf(""),
    val errorLogin: String? = null,
    val tramiteSeleccionado: TramiteItem? = null,
    val mostrarDetalleTramite: Boolean = false,
    val llamadaSolicitada: Boolean = false,
    val mensajeLlamada: String = "Te llamamos sin costo",
    val pestañaSeleccionada: Int = 0
)

class InicioViewModel(
    private val repository: NotariaRepository = NotariaRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(InicioUiState())
    val uiState: StateFlow<InicioUiState> = _uiState.asStateFlow()

    init {
        cargarDatos()
    }

    fun cargarDatos() {
        viewModelScope.launch {
            val tramites = repository.obtenerCatalogoTramitesRemoto()
            val sedes = repository.obtenerSedesRemoto()
            val solicitudes = repository.obtenerHistorialSolicitudes()

            _uiState.update {
                it.copy(
                    metricas = repository.obtenerMetricas(),
                    accesosRapidos = repository.obtenerAccesosRapidos(),
                    catalogoTramites = tramites,
                    caracteristicasNosotros = repository.obtenerCaracteristicasNosotros(),
                    sedes = sedes,
                    historialSolicitudes = solicitudes
                )
            }
        }
    }

    fun seleccionarPestaña(indice: Int) {
        _uiState.update { it.copy(pestañaSeleccionada = indice) }
    }

    fun onSolicitarLlamadaClick() {
        viewModelScope.launch {
            val correo = _uiState.value.correoUsuario
            repository.enviarSolicitudRemota(correo, "Solicitud de Llamada Asesor")
            _uiState.update {
                it.copy(
                    llamadaSolicitada = true,
                    mensajeLlamada = "¡Solicitud enviada a Xano! Te llamaremos"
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
                    mensajeLlamada = "¡Trámite '$nombreTramite' registrado en Xano!",
                    mostrarDetalleTramite = false
                )
            }
        }
        return true
    }

    fun cambiarModoRegistro(esRegistro: Boolean) {
        _uiState.update { it.copy(esModoRegistro = esRegistro) }
    }

    fun registrarUsuario(correo: String, pass: String, nombre: String) {
        if (correo.isNotBlank() && pass.isNotBlank() && nombre.isNotBlank()) {
            _uiState.update { currentState ->
                currentState.copy(
                    estaAutenticado = true,
                    correoUsuario = correo,
                    nombreUsuario = nombre,
                    correosRegistrados = currentState.correosRegistrados + correo,
                    errorLogin = null
                )
            }
        } else {
            _uiState.update { it.copy(errorLogin = "Por favor completa todos los campos.") }
        }
    }

    fun iniciarSesion(correo: String, pass: String) {
        if (correo.isNotBlank() && pass.isNotBlank()) {
            val ui = _uiState.value
            if (ui.correosRegistrados.contains(correo)) {
                val nombreExtraido = correo.substringBefore("@").replaceFirstChar { it.uppercase() }
                _uiState.update {
                    it.copy(
                        estaAutenticado = true,
                        correoUsuario = correo,
                        nombreUsuario = nombreExtraido,
                        errorLogin = null
                    )
                }
            } else {
                _uiState.update {
                    it.copy(errorLogin = "Este correo no esta registrado. Registrate primero")
                }
            }
        } else {
            _uiState.update { it.copy(errorLogin = "Ingresa correo y contraseña") }
        }
    }

    fun cerrarSesion() {
        _uiState.update {
            it.copy(
                estaAutenticado = false,
                correoUsuario = "",
                esModoRegistro = false
            )
        }
    }
}