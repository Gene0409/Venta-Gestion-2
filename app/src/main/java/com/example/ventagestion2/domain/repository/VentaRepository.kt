package com.example.ventagestion2.domain.repository

import com.example.ventagestion2.data.local.entity.VentaEntity
import kotlinx.coroutines.flow.Flow

interface VentaRepository {

    suspend fun insertar(venta: VentaEntity): Long
    suspend fun sincronizarPara(usuarioId: Long, rol: String)
    suspend fun actualizar(venta: VentaEntity)
    suspend fun obtenerPorId(id: Long): VentaEntity?

    fun obtenerTodas(): Flow<List<VentaEntity>>
    fun obtenerPorVendedor(vendedorId: Long): Flow<List<VentaEntity>>
    fun obtenerPorSupervisor(supervisorId: Long): Flow<List<VentaEntity>>

    fun obtenerPendientesPorSupervisor(
        supervisorId: Long
    ): Flow<List<VentaEntity>>

    fun obtenerPorEstado(estado: String): Flow<List<VentaEntity>>
    fun obtenerVentasPendientes(): Flow<List<VentaEntity>>
    fun obtenerVentasObservadas(): Flow<List<VentaEntity>>
    fun obtenerVentasAprobadas(): Flow<List<VentaEntity>>
    fun obtenerVentasRechazadas(): Flow<List<VentaEntity>>

    suspend fun enviarVenta(ventaId: Long, usuarioId: Long): Int
    suspend fun aprobarVenta(ventaId: Long, supervisorId: Long): Int

    suspend fun observarVenta(
        ventaId: Long,
        supervisorId: Long,
        observacion: String
    ): Int

    suspend fun rechazarVenta(
        ventaId: Long,
        supervisorId: Long,
        observacion: String
    ): Int

    fun contarVentas(): Flow<Int>
    fun contarPorEstado(estado: String): Flow<Int>
    fun contarPorVendedor(vendedorId: Long): Flow<Int>

    fun obtenerMontoTotalAprobado(): Flow<Long?>

    fun obtenerMontoAprobadoPorVendedor(
        vendedorId: Long
    ): Flow<Long?>

    suspend fun eliminarBorrador(
        ventaId: Long,
        vendedorId: Long
    ): Int
}