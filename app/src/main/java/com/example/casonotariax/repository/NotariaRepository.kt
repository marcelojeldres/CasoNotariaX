package com.example.casonotariax.repository

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import com.example.casonotariax.model.*
import com.example.casonotariax.network.NotariaApiService
import com.example.casonotariax.network.RetrofitClient

class NotariaRepository(
    private val api: NotariaApiService = RetrofitClient.apiService
) {

    fun obtenerMetricas(): List<Metrica> {
        return listOf(
            Metrica(valor = "+12 mil", etiqueta = "Trámites"),
            Metrica(valor = "98%", etiqueta = "Satisfacción"),
            Metrica(valor = "15 años", etiqueta = "Experiencia")
        )
    }

    fun obtenerAccesosRapidos(): List<AccesoRapido> {
        return listOf(
            AccesoRapido("tramites", "Trámites y precios", "Consulta opciones", Icons.Default.Description),
            AccesoRapido("asesor", "Hablar con un ase...", "Estamos para ayudarte", Icons.Default.ChatBubbleOutline),
            AccesoRapido("sedes", "Nuestras sedes", "Encuentra la más cercana", Icons.Default.Place),
            AccesoRapido("mis_tramites", "Mis trámites", "Seguimiento en línea", Icons.Default.Person)
        )
    }

    suspend fun obtenerCatalogoTramitesRemoto(): List<TramiteItem> {
        return try {
            val respuesta = api.obtenerTramites()
            if (respuesta.isSuccessful && !respuesta.body().isNullOrEmpty()) {
                respuesta.body()!!.map { dto ->
                    TramiteItem(
                        id = dto.codigo.ifBlank { dto.id.toString() },
                        titulo = dto.titulo,
                        descripcion = dto.descripcion,
                        descripcionDetallada = dto.descripcionDetallada,
                        precio = dto.precio,
                        tiempoEntrega = dto.tiempoEntrega,
                        icono = asignarIconoTramite(dto.codigo)
                    )
                }
            } else {
                obtenerCatalogoTramitesLocal()
            }
        } catch (e: Exception) {
            obtenerCatalogoTramitesLocal()
        }
    }

    suspend fun obtenerSedesRemoto(): List<SedeItem> {
        return try {
            val respuesta = api.obtenerSedes()
            if (respuesta.isSuccessful && !respuesta.body().isNullOrEmpty()) {
                respuesta.body()!!.map { dto ->
                    SedeItem(
                        id = dto.codigo.ifBlank { dto.id.toString() },
                        tipoEtiqueta = dto.tipoEtiqueta,
                        nombre = dto.nombre,
                        direccion = dto.direccion,
                        horario = dto.horario
                    )
                }
            } else {
                obtenerSedesLocal()
            }
        } catch (e: Exception) {
            obtenerSedesLocal()
        }
    }

    suspend fun enviarSolicitudRemota(correo: String, tipoSolicitud: String): Boolean {
        return try {
            val nuevaSolicitud = SolicitudXanoDto(
                usuarioCorreo = correo.ifBlank { "invitado@notariax.cl" },
                tipoSolicitud = tipoSolicitud,
                estado = "Enviado"
            )
            api.crearSolicitud(nuevaSolicitud).isSuccessful
        } catch (e: Exception) {
            false
        }
    }

    suspend fun obtenerHistorialSolicitudes(): List<SolicitudXanoDto> {
        return try {
            val respuesta = api.obtenerSolicitudes()
            if (respuesta.isSuccessful) respuesta.body() ?: emptyList() else emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun asignarIconoTramite(codigo: String) = when (codigo.lowercase()) {
        "poder" -> Icons.Default.Description
        "empresa" -> Icons.Default.Business
        "firma" -> Icons.Default.Fingerprint
        else -> Icons.Default.Shield
    }

    fun obtenerCaracteristicasNosotros(): List<CaracteristicaNosotros> {
        return listOf(
            CaracteristicaNosotros(
                titulo = "Seguridad Juridica",
                descripcion = "Documentos revisados por especialistas",
                icono = Icons.Default.VerifiedUser
            ),
            CaracteristicaNosotros(
                titulo = "Acompañamiento real",
                descripcion = "Asesores disponibles en cada paso",
                icono = Icons.Default.Person
            )
        )
    }

    fun obtenerCatalogoTramitesLocal(): List<TramiteItem> {
        return listOf(
            TramiteItem(
                id = "poder",
                titulo = "Poder notarial",
                descripcion = "Representación legal para trámites específicos o generales.",
                descripcionDetallada = "El poder notarial es un documento legal mediante el cual una persona (el poderdante) autoriza a otra (el apoderado) para actuar en su nombre en gestiones bancarias, administrativas, judiciales o comerciales.",
                precio = "$7.000 clp",
                tiempoEntrega = "24-48 h",
                icono = Icons.Default.Description
            ),
            TramiteItem(
                id = "firma",
                titulo = "Legalización de firma",
                descripcion = "Certifica tu firma de manera presencial o digital.",
                descripcionDetallada = "Acto mediante el cual el notario da fe de que una firma ha sido puesta en su presencia, comprobando la identidad del firmante.",
                precio = "$4.000 clp",
                tiempoEntrega = "El mismo día",
                icono = Icons.Default.Fingerprint
            )
        )
    }

    fun obtenerSedesLocal(): List<SedeItem> {
        return listOf(
            SedeItem(
                id = "AIEP",
                tipoEtiqueta = "SEDE PRINCIPAL",
                nombre = "Sede Aiep",
                direccion = "Av. vicuña Mackenna 4685",
                horario = "Lun-Vie - 8:30 a 18:00"
            )
        )
    }
}