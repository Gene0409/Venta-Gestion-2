package com.example.ventagestion2.data.repository

import android.content.Context
import android.net.Uri
import androidx.room.withTransaction
import com.example.ventagestion2.data.local.AppDatabase
import com.example.ventagestion2.data.local.entity.HistorialEntity
import com.example.ventagestion2.data.local.entity.UsuarioEntity
import com.example.ventagestion2.data.local.entity.VentaEntity
import com.example.ventagestion2.data.remote.ArchivoApi
import com.example.ventagestion2.data.remote.RetrofitClient
import com.example.ventagestion2.data.remote.RevisionApi
import com.example.ventagestion2.data.remote.RevisionVentaRequestDto
import com.example.ventagestion2.data.remote.VentaApi
import com.example.ventagestion2.data.remote.VentaRequestDto
import com.example.ventagestion2.data.remote.bodyOrThrow
import com.example.ventagestion2.data.remote.ensureSuccess
import com.example.ventagestion2.data.remote.toEntity
import com.example.ventagestion2.domain.repository.VentaRepository
import kotlinx.coroutines.flow.Flow
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File

class VentaRepositoryImpl(
    private val database: AppDatabase,
    private val ventaApi: VentaApi,
    private val revisionApi: RevisionApi,
    private val archivoApi: ArchivoApi,
    private val context: Context
) : VentaRepository {
    private val ventaDao = database.ventaDao()
    private val usuarioDao = database.usuarioDao()
    private val historialDao = database.historialDao()

    private fun esRol(usuarioRol: String, esperado: String) =
        usuarioRol.trim().equals(esperado, ignoreCase = true)

    private suspend fun validarVendedor(vendedorId: Long) {
        val vendedor = usuarioDao.obtenerPorId(vendedorId)
            ?: throw IllegalArgumentException("El vendedor no existe en la sesión local.")
        require(vendedor.activo) { "La cuenta del vendedor está desactivada." }
        require(esRol(vendedor.rol, "VENDEDOR")) { "Solo un vendedor puede registrar o modificar sus ventas." }
    }

    private suspend fun validarSupervisor(supervisorId: Long) {
        val supervisor = usuarioDao.obtenerPorId(supervisorId)
            ?: throw IllegalArgumentException("El supervisor no existe en la sesión local.")
        require(supervisor.activo) { "La cuenta del supervisor está desactivada." }
        require(esRol(supervisor.rol, "SUPERVISOR")) { "Solo un supervisor puede revisar ventas." }
    }

    private fun validarImportes(venta: VentaEntity) {
        require(venta.cantidad > 0) { "La cantidad debe ser mayor que cero." }
        require(venta.precioUnitario > 0) { "El precio debe ser mayor que cero." }
        require(venta.montoTotal == venta.cantidad.toLong() * venta.precioUnitario) {
            "El monto total no coincide con la cantidad y el precio."
        }
    }

    private suspend fun obtenerComprobanteRemoto(uri: String?): String? {
        if (uri.isNullOrBlank() || (!uri.startsWith("content://") && !uri.startsWith("file://"))) return uri
        val androidUri = Uri.parse(uri)
        val input = context.contentResolver.openInputStream(androidUri)
            ?: throw IllegalArgumentException("No se pudo leer la imagen del comprobante.")
        val temp = File.createTempFile("comprobante_", ".jpg", context.cacheDir)
        try {
            input.use { source -> temp.outputStream().use { source.copyTo(it) } }
            val mime = context.contentResolver.getType(androidUri) ?: "image/jpeg"
            val body = temp.asRequestBody(mime.toMediaTypeOrNull())
            val part = MultipartBody.Part.createFormData("archivo", temp.name, body)
            val archivo = archivoApi.subir(part).bodyOrThrow("No se pudo subir el comprobante")
            return archivo.url
        } finally {
            temp.delete()
        }
    }

    private fun request(venta: VentaEntity, comprobanteRemoto: String? = venta.comprobanteUri) =
        VentaRequestDto(
            clienteNombre = venta.clienteNombre.trim(),
            clienteContacto = venta.clienteContacto.trim(),
            descripcion = venta.descripcion.trim(),
            convenioId = venta.convenioId,
            convenioNombre = venta.convenioNombre,
            codigoAutorizacion = venta.codigoAutorizacion?.trim(),
            comprobanteUri = comprobanteRemoto,
            observacionVendedor = venta.observacionVendedor,
            cantidad = venta.cantidad,
            precioUnitario = venta.precioUnitario
        )

    private suspend fun guardarDesdeServidor(dto: com.example.ventagestion2.data.remote.VentaResponseDto): VentaEntity {
        asegurarUsuario(dto.vendedorId, "VENDEDOR", dto.vendedorNombre)
        asegurarUsuario(dto.supervisorId, "SUPERVISOR", null)
        val entidad = dto.toEntity()
        ventaDao.guardarVenta(entidad)
        return entidad
    }

    private suspend fun asegurarUsuario(id: Long?, rol: String, nombreCompleto: String?) {
        if (id == null || usuarioDao.obtenerPorId(id) != null) return
        val nombres = nombreCompleto?.split(" ", limit = 2).orEmpty()
        usuarioDao.guardarUsuario(
            UsuarioEntity(
                id = id,
                nombres = nombres.firstOrNull().orEmpty().ifBlank { rol.lowercase().replaceFirstChar { it.uppercase() } },
                apellidos = nombres.getOrNull(1).orEmpty(),
                nombreUsuario = "remoto_$id",
                correo = "remoto_$id@local.invalid",
                passwordHash = "",
                rol = rol,
                activo = true
            )
        )
    }

    override suspend fun insertar(venta: VentaEntity): Long {
        validarVendedor(venta.vendedorId)
        validarImportes(venta)
        val comprobante = obtenerComprobanteRemoto(venta.comprobanteUri)
        val response = ventaApi.crear(request(venta, comprobante))
            .bodyOrThrow("No se pudo registrar la venta en el servidor")
        database.withTransaction {
            guardarDesdeServidor(response)
            historialDao.insertarHistorial(
                HistorialEntity(ventaId = response.id, usuarioId = venta.vendedorId,
                    accion = "VENTA_CREADA", detalle = "Venta registrada y almacenada en el servidor.")
            )
        }
        return response.id
    }

    override suspend fun actualizar(venta: VentaEntity) {
        validarVendedor(venta.vendedorId)
        validarImportes(venta)
        val actual = ventaDao.obtenerPorId(venta.id)
            ?: throw IllegalArgumentException("Venta no encontrada.")
        require(actual.vendedorId == venta.vendedorId) { "No puedes cambiar el propietario de la venta." }
        require(actual.estado == "BORRADOR" || actual.estado == "OBSERVADA") {
            "Solo puedes editar borradores o ventas observadas."
        }
        val comprobante = obtenerComprobanteRemoto(venta.comprobanteUri)
        val response = ventaApi.actualizar(venta.id, request(venta, comprobante))
            .bodyOrThrow("No se pudo actualizar la venta en el servidor")
        database.withTransaction {
            guardarDesdeServidor(response)
            historialDao.insertarHistorial(
                HistorialEntity(ventaId = venta.id, usuarioId = venta.vendedorId,
                    accion = "VENTA_ACTUALIZADA", detalle = "Se actualizaron los datos de la venta.")
            )
        }
    }

    override suspend fun sincronizarPara(usuarioId: Long, rol: String) {
        val respuesta = when (rol.trim().uppercase()) {
            "VENDEDOR" -> ventaApi.misVentas().bodyOrThrow("No se pudieron sincronizar tus ventas")
            "SUPERVISOR" -> revisionApi.ventasAsignadas().bodyOrThrow("No se pudieron sincronizar las ventas asignadas")
            "ADMINISTRADOR", "ADMIN" -> ventaApi.todas().bodyOrThrow("No se pudieron sincronizar las ventas")
            else -> emptyList()
        }
        database.withTransaction {
            respuesta.forEach { dto -> guardarDesdeServidor(dto) }
        }
    }

    override suspend fun obtenerPorId(id: Long): VentaEntity? = ventaDao.obtenerPorId(id)
    override fun obtenerTodas(): Flow<List<VentaEntity>> = ventaDao.obtenerTodas()
    override fun obtenerPorVendedor(vendedorId: Long): Flow<List<VentaEntity>> = ventaDao.obtenerPorVendedor(vendedorId)
    override fun obtenerPorSupervisor(supervisorId: Long): Flow<List<VentaEntity>> = ventaDao.obtenerPorSupervisor(supervisorId)
    override fun obtenerPendientesPorSupervisor(supervisorId: Long): Flow<List<VentaEntity>> = ventaDao.obtenerPendientesPorSupervisor(supervisorId)
    override fun obtenerPorEstado(estado: String): Flow<List<VentaEntity>> = ventaDao.obtenerPorEstado(estado)
    override fun obtenerVentasPendientes(): Flow<List<VentaEntity>> = ventaDao.obtenerVentasPendientes()
    override fun obtenerVentasObservadas(): Flow<List<VentaEntity>> = ventaDao.obtenerVentasObservadas()
    override fun obtenerVentasAprobadas(): Flow<List<VentaEntity>> = ventaDao.obtenerVentasAprobadas()
    override fun obtenerVentasRechazadas(): Flow<List<VentaEntity>> = ventaDao.obtenerVentasRechazadas()

    override suspend fun enviarVenta(ventaId: Long, usuarioId: Long): Int {
        validarVendedor(usuarioId)
        val actual = ventaDao.obtenerPorId(ventaId) ?: return 0
        if (actual.vendedorId != usuarioId) return 0
        val response = ventaApi.enviar(ventaId).bodyOrThrow("No se pudo enviar la venta")
        database.withTransaction {
            guardarDesdeServidor(response)
            historialDao.insertarHistorial(HistorialEntity(
                ventaId = ventaId, usuarioId = usuarioId, accion = "VENTA_ENVIADA",
                detalle = "Venta enviada al supervisor para revisión."))
        }
        return 1
    }

    private suspend fun revisar(ventaId: Long, supervisorId: Long, estado: String, detalle: String?): Int {
        validarSupervisor(supervisorId)
        revisionApi.revisar(ventaId, RevisionVentaRequestDto(estado, detalle))
            .bodyOrThrow("No se pudo registrar la revisión")
        val response = ventaApi.obtener(ventaId).bodyOrThrow("No se pudo actualizar la venta local")
        database.withTransaction {
            guardarDesdeServidor(response)
            historialDao.insertarHistorial(HistorialEntity(
                ventaId = ventaId, usuarioId = supervisorId,
                accion = "VENTA_$estado", detalle = detalle ?: "El supervisor registró la revisión."))
        }
        return 1
    }

    override suspend fun aprobarVenta(ventaId: Long, supervisorId: Long): Int =
        revisar(ventaId, supervisorId, "APROBADA", null)

    override suspend fun observarVenta(ventaId: Long, supervisorId: Long, observacion: String): Int {
        require(observacion.isNotBlank()) { "Debes ingresar una observación." }
        return revisar(ventaId, supervisorId, "OBSERVADA", observacion.trim())
    }

    override suspend fun rechazarVenta(ventaId: Long, supervisorId: Long, observacion: String): Int {
        require(observacion.isNotBlank()) { "Debes indicar el motivo del rechazo." }
        return revisar(ventaId, supervisorId, "RECHAZADA", observacion.trim())
    }

    override fun contarVentas(): Flow<Int> = ventaDao.contarVentas()
    override fun contarPorEstado(estado: String): Flow<Int> = ventaDao.contarPorEstado(estado)
    override fun contarPorVendedor(vendedorId: Long): Flow<Int> = ventaDao.contarPorVendedor(vendedorId)
    override fun obtenerMontoTotalAprobado(): Flow<Long?> = ventaDao.obtenerMontoTotalAprobado()
    override fun obtenerMontoAprobadoPorVendedor(vendedorId: Long): Flow<Long?> = ventaDao.obtenerMontoAprobadoPorVendedor(vendedorId)

    override suspend fun eliminarBorrador(ventaId: Long, vendedorId: Long): Int {
        validarVendedor(vendedorId)
        val actual = ventaDao.obtenerPorId(ventaId) ?: return 0
        if (actual.vendedorId != vendedorId || actual.estado != "BORRADOR") return 0
        ventaApi.eliminarBorrador(ventaId).ensureSuccess("No se pudo eliminar el borrador")
        database.openHelper.writableDatabase.execSQL("DELETE FROM historial WHERE ventaId = ?", arrayOf(ventaId))
        return ventaDao.eliminarBorrador(ventaId, vendedorId)
    }
}
