
package com.example.ventagestion2.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Upsert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.ventagestion2.data.local.entity.VentaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface VentaDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertarVenta(venta: VentaEntity): Long

    @Upsert
    suspend fun guardarVenta(venta: VentaEntity)

    @Upsert
    suspend fun guardarVentas(ventas: List<VentaEntity>)

    @Update
    suspend fun actualizarVenta(venta: VentaEntity)


    @Query("DELETE FROM ventas")
    suspend fun limpiarVentas()

    @Query("SELECT * FROM ventas ORDER BY fechaCreacion DESC")
    fun obtenerTodas(): Flow<List<VentaEntity>>

    @Query("SELECT * FROM ventas WHERE id = :ventaId LIMIT 1")
    suspend fun obtenerPorId(ventaId: Long): VentaEntity?

    @Query("""
        SELECT * FROM ventas
        WHERE vendedorId = :vendedorId
        ORDER BY fechaCreacion DESC
    """)
    fun obtenerPorVendedor(vendedorId: Long): Flow<List<VentaEntity>>

    @Query("""
        SELECT * FROM ventas
        WHERE supervisorId = :supervisorId
        ORDER BY fechaCreacion DESC
    """)
    fun obtenerPorSupervisor(supervisorId: Long): Flow<List<VentaEntity>>

    @Query("""
        SELECT * FROM ventas
        WHERE supervisorId = :supervisorId
        AND estado = 'ENVIADA'
        ORDER BY fechaEnvio ASC
    """)
    fun obtenerPendientesPorSupervisor(
        supervisorId: Long
    ): Flow<List<VentaEntity>>

    @Query("""
        SELECT * FROM ventas
        WHERE estado = :estado
        ORDER BY fechaCreacion DESC
    """)
    fun obtenerPorEstado(estado: String): Flow<List<VentaEntity>>

    @Query("""
        SELECT * FROM ventas
        WHERE estado = 'ENVIADA'
        ORDER BY fechaEnvio ASC
    """)
    fun obtenerVentasPendientes(): Flow<List<VentaEntity>>

    @Query("""
        SELECT * FROM ventas
        WHERE estado = 'OBSERVADA'
        ORDER BY fechaActualizacion DESC
    """)
    fun obtenerVentasObservadas(): Flow<List<VentaEntity>>

    @Query("""
        SELECT * FROM ventas
        WHERE estado = 'APROBADA'
        ORDER BY fechaRevision DESC
    """)
    fun obtenerVentasAprobadas(): Flow<List<VentaEntity>>

    @Query("""
        SELECT * FROM ventas
        WHERE estado = 'RECHAZADA'
        ORDER BY fechaRevision DESC
    """)
    fun obtenerVentasRechazadas(): Flow<List<VentaEntity>>

    @Query("""
        UPDATE ventas
        SET estado = 'ENVIADA',
            fechaEnvio = :fecha,
            fechaActualizacion = :fecha,
            observacionSupervisor = NULL
        WHERE id = :ventaId
          AND vendedorId = :usuarioId
          AND supervisorId IS NOT NULL
          AND estado IN ('BORRADOR', 'OBSERVADA')
    """)
    suspend fun enviarVenta(
        ventaId: Long,
        usuarioId: Long,
        fecha: Long = System.currentTimeMillis()
    ): Int

    @Query("""
        UPDATE ventas
        SET estado = 'APROBADA',
            observacionSupervisor = NULL,
            fechaRevision = :fecha,
            fechaActualizacion = :fecha
        WHERE id = :ventaId
          AND estado = 'ENVIADA'
          AND supervisorId = :supervisorId
    """)
    suspend fun aprobarVenta(
        ventaId: Long,
        supervisorId: Long,
        fecha: Long = System.currentTimeMillis()
    ): Int

    @Query("""
        UPDATE ventas
        SET estado = 'OBSERVADA',
            observacionSupervisor = :observacion,
            fechaRevision = :fecha,
            fechaActualizacion = :fecha
        WHERE id = :ventaId
          AND estado = 'ENVIADA'
          AND supervisorId = :supervisorId
    """)
    suspend fun observarVenta(
        ventaId: Long,
        supervisorId: Long,
        observacion: String,
        fecha: Long = System.currentTimeMillis()
    ): Int

    @Query("""
        UPDATE ventas
        SET estado = 'RECHAZADA',
            observacionSupervisor = :observacion,
            fechaRevision = :fecha,
            fechaActualizacion = :fecha
        WHERE id = :ventaId
          AND estado = 'ENVIADA'
          AND supervisorId = :supervisorId
    """)
    suspend fun rechazarVenta(
        ventaId: Long,
        supervisorId: Long,
        observacion: String,
        fecha: Long = System.currentTimeMillis()
    ): Int

    @Query("SELECT COUNT(*) FROM ventas")
    fun contarVentas(): Flow<Int>

    @Query("SELECT COUNT(*) FROM ventas WHERE estado = :estado")
    fun contarPorEstado(estado: String): Flow<Int>

    @Query("SELECT COUNT(*) FROM ventas WHERE vendedorId = :vendedorId")
    fun contarPorVendedor(vendedorId: Long): Flow<Int>

    @Query("""
        SELECT SUM(montoTotal) FROM ventas
        WHERE estado = 'APROBADA'
    """)
    fun obtenerMontoTotalAprobado(): Flow<Long?>

    @Query("""
        SELECT SUM(montoTotal) FROM ventas
        WHERE estado = 'APROBADA'
        AND vendedorId = :vendedorId
    """)
    fun obtenerMontoAprobadoPorVendedor(
        vendedorId: Long
    ): Flow<Long?>

    @Query("""
        DELETE FROM ventas
        WHERE id = :ventaId
        AND estado = 'BORRADOR'
        AND vendedorId = :vendedorId
    """)
    suspend fun eliminarBorrador(
        ventaId: Long,
        vendedorId: Long
    ): Int
}
