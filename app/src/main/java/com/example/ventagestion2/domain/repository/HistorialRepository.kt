
package com.example.ventagestion2.domain.repository

import com.example.ventagestion2.data.local.entity.HistorialEntity
import kotlinx.coroutines.flow.Flow

interface HistorialRepository {

    suspend fun insertar(historial: HistorialEntity): Long
    suspend fun sincronizar()

    fun obtenerTodo(): Flow<List<HistorialEntity>>

    fun obtenerPorVenta(ventaId: Long): Flow<List<HistorialEntity>>

    fun obtenerPorUsuario(usuarioId: Long): Flow<List<HistorialEntity>>

    fun obtenerPorAccion(accion: String): Flow<List<HistorialEntity>>

    fun obtenerPorPeriodo(
        fechaInicio: Long,
        fechaFin: Long
    ): Flow<List<HistorialEntity>>

    fun contarRegistros(): Flow<Int>

    suspend fun obtenerUltimoMovimiento(
        ventaId: Long
    ): HistorialEntity?
}
