
package com.example.ventagestion2.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Upsert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.ventagestion2.data.local.entity.HistorialEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface HistorialDao {

    // Registrar una acción en el historial
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertarHistorial(
        historial: HistorialEntity
    ): Long

    @Upsert
    suspend fun guardarHistorial(registros: List<HistorialEntity>)

    @Query("DELETE FROM historial")
    suspend fun limpiarHistorial()

    // Consultar todo el historial
    @Query("""
        SELECT * FROM historial
        ORDER BY fecha DESC
    """)
    fun obtenerTodo(): Flow<List<HistorialEntity>>

    // Consultar historial de una venta
    @Query("""
        SELECT * FROM historial
        WHERE ventaId = :ventaId
        ORDER BY fecha DESC
    """)
    fun obtenerPorVenta(
        ventaId: Long
    ): Flow<List<HistorialEntity>>

    // Consultar historial de un usuario
    @Query("""
        SELECT * FROM historial
        WHERE usuarioId = :usuarioId
        ORDER BY fecha DESC
    """)
    fun obtenerPorUsuario(
        usuarioId: Long
    ): Flow<List<HistorialEntity>>

    // Consultar historial por tipo de acción
    @Query("""
        SELECT * FROM historial
        WHERE accion = :accion
        ORDER BY fecha DESC
    """)
    fun obtenerPorAccion(
        accion: String
    ): Flow<List<HistorialEntity>>

    // Consultar historial entre dos fechas
    @Query("""
        SELECT * FROM historial
        WHERE fecha BETWEEN :fechaInicio AND :fechaFin
        ORDER BY fecha DESC
    """)
    fun obtenerPorPeriodo(
        fechaInicio: Long,
        fechaFin: Long
    ): Flow<List<HistorialEntity>>

    // Contar acciones registradas
    @Query("SELECT COUNT(*) FROM historial")
    fun contarRegistros(): Flow<Int>

    // Consultar el último movimiento de una venta
    @Query("""
        SELECT * FROM historial
        WHERE ventaId = :ventaId
        ORDER BY fecha DESC
        LIMIT 1
    """)
    suspend fun obtenerUltimoMovimiento(
        ventaId: Long
    ): HistorialEntity?
}
