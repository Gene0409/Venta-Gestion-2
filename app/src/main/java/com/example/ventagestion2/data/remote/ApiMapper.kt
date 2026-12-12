package com.example.ventagestion2.data.remote

import com.example.ventagestion2.data.local.entity.HistorialEntity
import com.example.ventagestion2.data.local.entity.UsuarioEntity
import com.example.ventagestion2.data.local.entity.VentaEntity
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeParseException

internal fun parseServerDate(value: String?): Long = try {
    if (value.isNullOrBlank()) System.currentTimeMillis()
    else LocalDateTime.parse(value).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
} catch (_: DateTimeParseException) {
    System.currentTimeMillis()
}

internal fun UsuarioResponseDto.toEntity(): UsuarioEntity = UsuarioEntity(
    id = id,
    nombres = nombres,
    apellidos = apellidos,
    nombreUsuario = nombreUsuario,
    correo = correo,
    passwordHash = "",
    rol = rol,
    telefono = telefono.orEmpty(),
    activo = activo,
    supervisorId = supervisorId,
    fechaCreacion = parseServerDate(fechaCreacion),
    fechaActualizacion = parseServerDate(fechaActualizacion)
)

internal fun VentaResponseDto.toEntity(): VentaEntity = VentaEntity(
    id = id,
    vendedorId = vendedorId,
    supervisorId = supervisorId,
    clienteNombre = clienteNombre,
    clienteContacto = clienteContacto.orEmpty(),
    descripcion = descripcion,
    convenioId = convenioId,
    convenioNombre = convenioNombre,
    codigoAutorizacion = codigoAutorizacion,
    comprobanteUri = comprobanteUri,
    observacionVendedor = observacionVendedor,
    cantidad = cantidad,
    precioUnitario = precioUnitario,
    montoTotal = montoTotal,
    estado = estado,
    observacionSupervisor = observacionSupervisor,
    fechaCreacion = parseServerDate(fechaCreacion),
    fechaActualizacion = parseServerDate(fechaActualizacion),
    fechaEnvio = fechaEnvio?.let(::parseServerDate),
    fechaRevision = fechaRevision?.let(::parseServerDate)
)

internal fun CambioVentaResponseDto.toEntity(): HistorialEntity = HistorialEntity(
    id = id,
    ventaId = ventaId,
    usuarioId = usuarioId,
    accion = accion,
    detalle = detalle,
    fecha = parseServerDate(fecha)
)

internal fun UsuarioEntity.toActualizarDto(): UsuarioActualizarRequestDto = UsuarioActualizarRequestDto(
    nombres = nombres,
    apellidos = apellidos,
    nombreUsuario = nombreUsuario,
    correo = correo,
    rol = rol,
    telefono = telefono,
    activo = activo,
    supervisorId = supervisorId
)
