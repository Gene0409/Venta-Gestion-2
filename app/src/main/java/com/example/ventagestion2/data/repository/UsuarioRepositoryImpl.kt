package com.example.ventagestion2.data.repository

import com.example.ventagestion2.data.local.dao.UsuarioDao
import com.example.ventagestion2.data.local.entity.UsuarioEntity
import com.example.ventagestion2.data.remote.AsignarSupervisorRequestDto
import com.example.ventagestion2.data.remote.CambiarPasswordRequestDto
import com.example.ventagestion2.data.remote.UsuarioApi
import com.example.ventagestion2.data.remote.bodyOrThrow
import com.example.ventagestion2.data.remote.ensureSuccess
import com.example.ventagestion2.data.remote.toActualizarDto
import com.example.ventagestion2.data.remote.toEntity
import com.example.ventagestion2.domain.repository.UsuarioRepository
import kotlinx.coroutines.flow.Flow

class UsuarioRepositoryImpl(
    private val usuarioDao: UsuarioDao,
    private val usuarioApi: UsuarioApi
) : UsuarioRepository {

    override suspend fun insertar(usuario: UsuarioEntity): Long = usuarioDao.insertarUsuario(usuario)
    override suspend fun insertarPrimerAdministrador(usuario: UsuarioEntity): Long =
        usuarioDao.insertarPrimerAdministrador(usuario)

    override suspend fun actualizar(usuario: UsuarioEntity) {
        val remoto = usuarioApi.actualizar(usuario.id, usuario.toActualizarDto())
            .bodyOrThrow("No se pudo actualizar el usuario")
        usuarioDao.guardarUsuario(remoto.toEntity())
    }

    override suspend fun obtenerPorId(id: Long): UsuarioEntity? = usuarioDao.obtenerPorId(id)
    override suspend fun obtenerPorNombreUsuario(nombreUsuario: String): UsuarioEntity? =
        usuarioDao.obtenerPorNombreUsuario(nombreUsuario)
    override suspend fun obtenerPorCorreo(correo: String): UsuarioEntity? = usuarioDao.obtenerPorCorreo(correo)
    override fun obtenerTodos(): Flow<List<UsuarioEntity>> = usuarioDao.obtenerTodos()
    override fun obtenerUsuariosActivos(): Flow<List<UsuarioEntity>> = usuarioDao.obtenerUsuariosActivos()
    override fun obtenerPorRol(rol: String): Flow<List<UsuarioEntity>> = usuarioDao.obtenerPorRol(rol)
    override fun contarUsuariosActivos(): Flow<Int> = usuarioDao.contarUsuariosActivos()

    override suspend fun desactivarUsuario(id: Long) {
        usuarioApi.desactivar(id).ensureSuccess("No se pudo desactivar el usuario")
        usuarioDao.desactivarUsuario(id)
    }

    override suspend fun activarUsuario(id: Long) {
        usuarioApi.activar(id).ensureSuccess("No se pudo activar el usuario")
        usuarioDao.activarUsuario(id)
    }

    override suspend fun actualizarPassword(id: Long, nuevoHash: String) {
        // Este método antiguo solo actualizaba Room. El flujo nuevo usa cambiarPasswordRemoto.
        usuarioDao.actualizarPassword(id, nuevoHash)
    }

    suspend fun cambiarPasswordRemoto(id: Long, nuevaPassword: String) {
        usuarioApi.cambiarPassword(id, CambiarPasswordRequestDto(nuevaPassword))
            .ensureSuccess("No se pudo cambiar la contraseña")
    }

    override fun obtenerVendedoresAsignados(supervisorId: Long): Flow<List<UsuarioEntity>> =
        usuarioDao.obtenerVendedoresAsignados(supervisorId)
    override fun obtenerVendedoresSinSupervisor(): Flow<List<UsuarioEntity>> =
        usuarioDao.obtenerVendedoresSinSupervisor()

    override suspend fun asignarSupervisor(vendedorId: Long, supervisorId: Long) {
        require(vendedorId != supervisorId) { "Un usuario no puede supervisarse a sí mismo." }
        val vendedor = usuarioDao.obtenerPorId(vendedorId)
            ?: throw IllegalArgumentException("El vendedor no existe.")
        val supervisor = usuarioDao.obtenerPorId(supervisorId)
            ?: throw IllegalArgumentException("El supervisor no existe.")
        require(vendedor.rol.equals("VENDEDOR", true)) { "El usuario seleccionado no es vendedor." }
        require(supervisor.rol.equals("SUPERVISOR", true)) { "El usuario seleccionado no es supervisor." }
        usuarioDao.guardarUsuario(usuarioApi.asignarSupervisor(vendedorId, AsignarSupervisorRequestDto(supervisorId))
            .bodyOrThrow("No se pudo asignar el supervisor").toEntity())
    }

    override suspend fun quitarSupervisor(vendedorId: Long) {
        usuarioApi.quitarSupervisor(vendedorId).ensureSuccess("No se pudo quitar la asignación")
        usuarioDao.quitarSupervisor(vendedorId)
    }
}
