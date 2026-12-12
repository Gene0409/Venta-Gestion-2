package com.example.ventagestion2.data.repository

import androidx.room.withTransaction
import com.example.ventagestion2.data.local.AppDatabase
import com.example.ventagestion2.data.local.dao.HistorialDao
import com.example.ventagestion2.data.local.dao.UsuarioDao
import com.example.ventagestion2.data.local.entity.HistorialEntity
import com.example.ventagestion2.data.local.entity.UsuarioEntity
import com.example.ventagestion2.data.remote.HistorialApi
import com.example.ventagestion2.data.remote.bodyOrThrow
import com.example.ventagestion2.data.remote.toEntity
import com.example.ventagestion2.domain.repository.HistorialRepository
import kotlinx.coroutines.flow.Flow

class HistorialRepositoryImpl(
    private val historialDao: HistorialDao,
    private val historialApi: HistorialApi,
    private val database: AppDatabase,
    private val usuarioDao: UsuarioDao
) : HistorialRepository {
    override suspend fun insertar(historial: HistorialEntity): Long = historialDao.insertarHistorial(historial)

    override suspend fun sincronizar() {
        val cambios = historialApi.movimientos().bodyOrThrow("No se pudo sincronizar el historial")
        database.withTransaction {
            // Asegura las claves foráneas de los usuarios que realizaron cada movimiento.
            // Puede tratarse de un administrador que no aparezca en la lista local del supervisor.
            cambios.forEach { cambio ->
                if (usuarioDao.obtenerPorId(cambio.usuarioId) == null) {
                    val nombre = cambio.usuarioNombre.orEmpty().trim().split(" ", limit = 2)
                    usuarioDao.guardarUsuario(
                        UsuarioEntity(
                            id = cambio.usuarioId,
                            nombres = nombre.firstOrNull().orEmpty().ifBlank { "Usuario" },
                            apellidos = nombre.getOrNull(1).orEmpty(),
                            nombreUsuario = "remoto_${cambio.usuarioId}",
                            correo = "remoto_${cambio.usuarioId}@local.invalid",
                            passwordHash = "",
                            rol = "REMOTO",
                            telefono = "",
                            activo = true
                        )
                    )
                }
            }
            historialDao.limpiarHistorial()
            val validos = cambios.map { it.toEntity() }.filter { cambio ->
                database.ventaDao().obtenerPorId(cambio.ventaId) != null &&
                    usuarioDao.obtenerPorId(cambio.usuarioId) != null
            }
            if (validos.isNotEmpty()) historialDao.guardarHistorial(validos)
        }
    }

    override fun obtenerTodo(): Flow<List<HistorialEntity>> = historialDao.obtenerTodo()
    override fun obtenerPorVenta(ventaId: Long): Flow<List<HistorialEntity>> = historialDao.obtenerPorVenta(ventaId)
    override fun obtenerPorUsuario(usuarioId: Long): Flow<List<HistorialEntity>> = historialDao.obtenerPorUsuario(usuarioId)
    override fun obtenerPorAccion(accion: String): Flow<List<HistorialEntity>> = historialDao.obtenerPorAccion(accion)
    override fun obtenerPorPeriodo(fechaInicio: Long, fechaFin: Long): Flow<List<HistorialEntity>> = historialDao.obtenerPorPeriodo(fechaInicio, fechaFin)
    override fun contarRegistros(): Flow<Int> = historialDao.contarRegistros()
    override suspend fun obtenerUltimoMovimiento(ventaId: Long): HistorialEntity? = historialDao.obtenerUltimoMovimiento(ventaId)
}
