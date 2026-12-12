package com.example.ventagestion2.data

import android.content.Context
import androidx.room.withTransaction
import com.example.ventagestion2.data.local.AppDatabase
import com.example.ventagestion2.data.local.entity.UsuarioEntity
import com.example.ventagestion2.data.remote.LoginRequestDto
import com.example.ventagestion2.data.remote.CambiarPasswordRequestDto
import com.example.ventagestion2.data.remote.ensureSuccess
import com.example.ventagestion2.data.remote.RetrofitClient
import com.example.ventagestion2.data.remote.SessionManager
import com.example.ventagestion2.data.remote.bodyOrThrow
import com.example.ventagestion2.data.remote.toEntity
import com.example.ventagestion2.data.repository.HistorialRepositoryImpl
import com.example.ventagestion2.data.repository.UsuarioRepositoryImpl
import com.example.ventagestion2.data.repository.VentaRepositoryImpl
import com.example.ventagestion2.domain.repository.UsuarioRepository
import com.example.ventagestion2.domain.repository.VentaRepository

class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    private val database: AppDatabase = AppDatabase.getDatabase(appContext)
    val sessionManager = SessionManager(appContext)

    init { RetrofitClient.inicializar(sessionManager) }

    val usuarioRepository: UsuarioRepository =
        UsuarioRepositoryImpl(database.usuarioDao(), RetrofitClient.usuarioApi)
    val ventaRepository: VentaRepository =
        VentaRepositoryImpl(database, RetrofitClient.ventaApi, RetrofitClient.revisionApi,
            RetrofitClient.archivoApi, appContext)
    val historialRepository: HistorialRepositoryImpl =
        HistorialRepositoryImpl(database.historialDao(), RetrofitClient.historialApi, database, database.usuarioDao())

    suspend fun autenticar(nombreUsuario: String, password: String): UsuarioEntity {
        val login = RetrofitClient.authApi.login(LoginRequestDto(nombreUsuario.trim(), password))
            .bodyOrThrow("No fue posible iniciar sesión")
        sessionManager.guardarToken(login.token)
        return try {
            val perfil = RetrofitClient.authApi.me().bodyOrThrow("No fue posible cargar el perfil")
            val usuario = perfil.toEntity()
            // Descarta cachés de una sesión anterior (incluidos datos locales heredados)
            // para evitar colisiones entre IDs de Room y los IDs canónicos del servidor.
            database.withTransaction {
                database.historialDao().limpiarHistorial()
                database.ventaDao().limpiarVentas()
                database.usuarioDao().limpiarUsuarios()
            }
            database.usuarioDao().guardarUsuario(usuario)
            guardarUsuarioRelacionado(usuario.supervisorId, "SUPERVISOR")
            sincronizarUsuarios(usuario.rol)
            usuario
        } catch (error: Exception) {
            sessionManager.cerrarSesion()
            throw error
        }
    }

    suspend fun guardarUsuarioDesdeApi(dto: com.example.ventagestion2.data.remote.UsuarioResponseDto): UsuarioEntity {
        val usuario = dto.toEntity()
        database.usuarioDao().guardarUsuario(usuario)
        guardarUsuarioRelacionado(usuario.supervisorId, "SUPERVISOR")
        return usuario
    }

    suspend fun sincronizarUsuarios(rolActual: String) {
        val respuesta = when (rolActual.uppercase()) {
            "ADMINISTRADOR" -> RetrofitClient.usuarioApi.listar().bodyOrThrow("No se pudieron cargar los usuarios")
            "SUPERVISOR" -> RetrofitClient.usuarioApi.misVendedores().bodyOrThrow("No se pudieron cargar los vendedores")
            else -> emptyList()
        }
        if (respuesta.isNotEmpty()) database.usuarioDao().guardarUsuarios(respuesta.map { it.toEntity() })
    }

    suspend fun guardarUsuarioRelacionado(id: Long?, rol: String) {
        if (id == null || database.usuarioDao().obtenerPorId(id) != null) return
        database.usuarioDao().guardarUsuario(
            UsuarioEntity(id = id, nombres = rol.lowercase().replaceFirstChar { it.uppercase() },
                apellidos = "", nombreUsuario = "remoto_$id", correo = "remoto_$id@local.invalid",
                passwordHash = "", rol = rol, telefono = "", activo = true)
        )
    }

    suspend fun cambiarPassword(id: Long, nueva: String) {
        RetrofitClient.usuarioApi.cambiarPassword(id, CambiarPasswordRequestDto(nueva))
            .ensureSuccess("No se pudo cambiar la contraseña")
    }

    fun cerrarSesion() { sessionManager.cerrarSesion() }
}
