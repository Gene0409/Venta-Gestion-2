
package com.example.ventagestion2.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Upsert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Transaction
import com.example.ventagestion2.data.local.entity.UsuarioEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UsuarioDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertarUsuario(usuario: UsuarioEntity): Long

    @Upsert
    suspend fun guardarUsuario(usuario: UsuarioEntity)

    @Upsert
    suspend fun guardarUsuarios(usuarios: List<UsuarioEntity>)

    @Update
    suspend fun actualizarUsuario(usuario: UsuarioEntity)


    @Query("DELETE FROM usuarios")
    suspend fun limpiarUsuarios()

    @Query("SELECT COUNT(*) FROM usuarios")
    suspend fun contarTodosLosUsuarios(): Int

    @Transaction
    suspend fun insertarPrimerAdministrador(
        usuario: UsuarioEntity
    ): Long {
        check(contarTodosLosUsuarios() == 0) {
            "Ya existe una cuenta registrada. No se puede crear otro administrador inicial."
        }

        require(usuario.rol == "ADMINISTRADOR") {
            "La primera cuenta debe ser administradora."
        }

        require(usuario.passwordHash.startsWith("pbkdf2$")) {
            "La contraseña debe estar protegida con PBKDF2."
        }

        return insertarUsuario(usuario)
    }

    @Query("SELECT * FROM usuarios ORDER BY nombres ASC")
    fun obtenerTodos(): Flow<List<UsuarioEntity>>

    @Query("""
        SELECT * FROM usuarios
        WHERE activo = 1
        ORDER BY nombres ASC
    """)
    fun obtenerUsuariosActivos(): Flow<List<UsuarioEntity>>

    @Query("""
        SELECT * FROM usuarios
        WHERE id = :usuarioId
        LIMIT 1
    """)
    suspend fun obtenerPorId(usuarioId: Long): UsuarioEntity?

    @Query("""
        SELECT * FROM usuarios
        WHERE nombreUsuario = :nombreUsuario
        LIMIT 1
    """)
    suspend fun obtenerPorNombreUsuario(nombreUsuario: String): UsuarioEntity?

    @Query("""
        SELECT * FROM usuarios
        WHERE correo = :correo
        LIMIT 1
    """)
    suspend fun obtenerPorCorreo(correo: String): UsuarioEntity?

    @Query("""
        SELECT * FROM usuarios
        WHERE rol = :rol
          AND activo = 1
        ORDER BY nombres ASC
    """)
    fun obtenerPorRol(rol: String): Flow<List<UsuarioEntity>>

    @Query("""
        SELECT COUNT(*)
        FROM usuarios
        WHERE activo = 1
    """)
    fun contarUsuariosActivos(): Flow<Int>

    @Query("""
        UPDATE usuarios
        SET activo = 0,
            fechaActualizacion = :fecha
        WHERE id = :usuarioId
    """)
    suspend fun desactivarUsuario(
        usuarioId: Long,
        fecha: Long = System.currentTimeMillis()
    )

    @Query("""
        UPDATE usuarios
        SET activo = 1,
            fechaActualizacion = :fecha
        WHERE id = :usuarioId
    """)
    suspend fun activarUsuario(
        usuarioId: Long,
        fecha: Long = System.currentTimeMillis()
    )

    @Query("""
        UPDATE usuarios
        SET passwordHash = :nuevoHash,
            fechaActualizacion = :fecha
        WHERE id = :usuarioId
    """)
    suspend fun actualizarPassword(
        usuarioId: Long,
        nuevoHash: String,
        fecha: Long = System.currentTimeMillis()
    )

    @Query("""
        SELECT * FROM usuarios
        WHERE supervisorId = :supervisorId
          AND rol = 'VENDEDOR'
          AND activo = 1
        ORDER BY nombres ASC
    """)
    fun obtenerVendedoresAsignados(
        supervisorId: Long
    ): Flow<List<UsuarioEntity>>

    @Query("""
        SELECT * FROM usuarios
        WHERE rol = 'VENDEDOR'
          AND activo = 1
          AND supervisorId IS NULL
        ORDER BY nombres ASC
    """)
    fun obtenerVendedoresSinSupervisor(): Flow<List<UsuarioEntity>>

    @Query("""
        UPDATE usuarios
        SET supervisorId = :supervisorId,
            fechaActualizacion = :fecha
        WHERE id = :vendedorId
          AND rol = 'VENDEDOR'
          AND activo = 1
    """)
    suspend fun asignarSupervisor(
        vendedorId: Long,
        supervisorId: Long,
        fecha: Long = System.currentTimeMillis()
    )

    @Query("""
        UPDATE usuarios
        SET supervisorId = NULL,
            fechaActualizacion = :fecha
        WHERE id = :vendedorId
          AND rol = 'VENDEDOR'
    """)
    suspend fun quitarSupervisor(
        vendedorId: Long,
        fecha: Long = System.currentTimeMillis()
    )
}
