package com.example.ventagestion2.data.remote

import com.google.gson.annotations.SerializedName

// DTOs separados de las entidades Room para mantener estable la persistencia local.
data class LoginRequestDto(val nombreUsuario: String, val password: String)
data class LoginResponseDto(
    val token: String,
    val tipoToken: String? = "Bearer",
    val id: Long,
    val nombreUsuario: String,
    val nombres: String,
    val apellidos: String,
    val correo: String,
    val rol: String
)

data class UsuarioResponseDto(
    val id: Long,
    val nombres: String,
    val apellidos: String,
    val nombreUsuario: String,
    val correo: String,
    val rol: String,
    val telefono: String? = "",
    val activo: Boolean = true,
    val supervisorId: Long? = null,
    val fechaCreacion: String? = null,
    val fechaActualizacion: String? = null
)

data class UsuarioCrearRequestDto(
    val nombres: String,
    val apellidos: String,
    val nombreUsuario: String,
    val correo: String,
    val password: String,
    val rol: String,
    val telefono: String = "",
    val supervisorId: Long? = null
)

data class UsuarioActualizarRequestDto(
    val nombres: String,
    val apellidos: String,
    val nombreUsuario: String,
    val correo: String,
    val rol: String,
    val telefono: String = "",
    val activo: Boolean = true,
    val supervisorId: Long? = null
)

data class CambiarPasswordRequestDto(val nuevaPassword: String)
data class AsignarSupervisorRequestDto(val supervisorId: Long)

data class VentaRequestDto(
    val clienteNombre: String,
    val clienteContacto: String,
    val descripcion: String,
    val convenioId: String?,
    val convenioNombre: String?,
    val codigoAutorizacion: String?,
    val comprobanteUri: String?,
    val observacionVendedor: String?,
    val cantidad: Int,
    val precioUnitario: Long
)

data class VentaResponseDto(
    val id: Long,
    val vendedorId: Long,
    val vendedorNombre: String? = null,
    val supervisorId: Long? = null,
    val clienteNombre: String,
    val clienteContacto: String? = "",
    val descripcion: String,
    val convenioId: String? = null,
    val convenioNombre: String? = null,
    val codigoAutorizacion: String? = null,
    val comprobanteUri: String? = null,
    val observacionVendedor: String? = null,
    val cantidad: Int,
    val precioUnitario: Long,
    val montoTotal: Long,
    val estado: String,
    val observacionSupervisor: String? = null,
    val fechaCreacion: String? = null,
    val fechaActualizacion: String? = null,
    val fechaEnvio: String? = null,
    val fechaRevision: String? = null
)

data class RevisionVentaRequestDto(val estado: String, val observacion: String? = null)
data class EstadoVentaResponseDto(val ventaId: Long, val estado: String, val mensaje: String)
data class CambioVentaResponseDto(
    val id: Long,
    val ventaId: Long,
    val usuarioId: Long,
    val usuarioNombre: String? = null,
    val accion: String,
    val detalle: String,
    val fecha: String? = null
)
data class ArchivoResponseDto(val nombre: String, val url: String)

// Respuesta de mindicador.cl: https://mindicador.cl/api/uf
data class SerieIndicadorDto(
    val fecha: String,
    val valor: Double
)

data class IndicadorSerieResponseDto(
    val codigo: String? = null,
    val nombre: String? = null,
    val serie: List<SerieIndicadorDto> = emptyList()
)
