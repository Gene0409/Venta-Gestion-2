
package com.example.ventagestion2.domain.repository

import com.example.ventagestion2.data.local.entity.UsuarioEntity
import kotlinx.coroutines.flow.Flow

interface UsuarioRepository {

    suspend fun insertar(usuario: UsuarioEntity): Long

    suspend fun insertarPrimerAdministrador(
        usuario: UsuarioEntity
    ): Long

    suspend fun actualizar(usuario: UsuarioEntity)

    suspend fun obtenerPorId(id: Long): UsuarioEntity?

    suspend fun obtenerPorNombreUsuario(
        nombreUsuario: String
    ): UsuarioEntity?

    suspend fun obtenerPorCorreo(
        correo: String
    ): UsuarioEntity?

    fun obtenerTodos(): Flow<List<UsuarioEntity>>

    fun obtenerUsuariosActivos(): Flow<List<UsuarioEntity>>

    fun obtenerPorRol(
        rol: String
    ): Flow<List<UsuarioEntity>>

    fun contarUsuariosActivos(): Flow<Int>

    suspend fun desactivarUsuario(id: Long)

    suspend fun activarUsuario(id: Long)

    suspend fun actualizarPassword(
        id: Long,
        nuevoHash: String
    )

    fun obtenerVendedoresAsignados(
        supervisorId: Long
    ): Flow<List<UsuarioEntity>>

    fun obtenerVendedoresSinSupervisor(): Flow<List<UsuarioEntity>>

    suspend fun asignarSupervisor(
        vendedorId: Long,
        supervisorId: Long
    )

    suspend fun quitarSupervisor(
        vendedorId: Long
    )
}
