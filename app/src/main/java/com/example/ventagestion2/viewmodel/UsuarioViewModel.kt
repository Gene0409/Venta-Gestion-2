
package com.example.ventagestion2.viewmodel

import android.app.Application
import android.util.Base64
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ventagestion2.VentaGestionApp
import com.example.ventagestion2.data.remote.RetrofitClient
import com.example.ventagestion2.data.remote.UsuarioCrearRequestDto
import com.example.ventagestion2.data.remote.bodyOrThrow
import com.example.ventagestion2.data.local.entity.UsuarioEntity
import com.example.ventagestion2.domain.repository.UsuarioRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

class UsuarioViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val appContainer = (application as VentaGestionApp).appContainer
    private val repository: UsuarioRepository = appContainer.usuarioRepository

    // =================================================
    // ESTADOS DE USUARIOS
    // =================================================

    private val _usuarios =
        MutableStateFlow<List<UsuarioEntity>>(emptyList())

    val usuarios: StateFlow<List<UsuarioEntity>> =
        _usuarios.asStateFlow()

    private val _usuariosActivos =
        MutableStateFlow<List<UsuarioEntity>>(emptyList())

    val usuariosActivos: StateFlow<List<UsuarioEntity>> =
        _usuariosActivos.asStateFlow()

    private val _mensaje =
        MutableStateFlow<String?>(null)

    val mensaje: StateFlow<String?> =
        _mensaje.asStateFlow()

    // =================================================
    // ESTADOS DE AUTENTICACIÓN
    // =================================================

    private val _usuarioAutenticado =
        MutableStateFlow<UsuarioEntity?>(null)

    val usuarioAutenticado: StateFlow<UsuarioEntity?> =
        _usuarioAutenticado.asStateFlow()

    private val _errorLogin =
        MutableStateFlow<String?>(null)

    val errorLogin: StateFlow<String?> =
        _errorLogin.asStateFlow()

    private val _loginCargando =
        MutableStateFlow(false)

    val loginCargando: StateFlow<Boolean> =
        _loginCargando.asStateFlow()

    // =================================================
    // CONFIGURACIÓN INICIAL
    // null = comprobando; true = falta crear administrador
    // false = ya existe al menos un usuario
    // =================================================

    private val _requierePrimerAdministrador =
        MutableStateFlow<Boolean?>(null)

    val requierePrimerAdministrador: StateFlow<Boolean?> =
        _requierePrimerAdministrador.asStateFlow()

    private val _creacionInicialCargando =
        MutableStateFlow(false)

    val creacionInicialCargando: StateFlow<Boolean> =
        _creacionInicialCargando.asStateFlow()

    // =================================================
    // INICIALIZACIÓN
    // =================================================

    init {
        viewModelScope.launch {
            repository.obtenerTodos().collect { lista ->
                _usuarios.value = lista
            }
        }

        viewModelScope.launch {
            repository.obtenerUsuariosActivos().collect { lista ->
                _usuariosActivos.value = lista
            }
        }

        comprobarPrimerAdministrador()
    }

    private fun comprobarPrimerAdministrador() {
        // Las cuentas iniciales se crean en el backend al iniciar el perfil local.
        // No se permite crear un administrador solo en Room.
        _requierePrimerAdministrador.value = false
    }

    // =================================================
    // CREAR PRIMER ADMINISTRADOR
    // =================================================

    fun crearPrimerAdministrador(
        nombres: String,
        apellidos: String,
        nombreUsuario: String,
        correo: String,
        password: String,
        telefono: String
    ) {
        if (_creacionInicialCargando.value) return

        viewModelScope.launch {
            _creacionInicialCargando.value = true
            _mensaje.value = null

            try {
                require(nombres.isNotBlank()) {
                    "Ingresa los nombres."
                }

                require(apellidos.isNotBlank()) {
                    "Ingresa los apellidos."
                }

                require(nombreUsuario.isNotBlank()) {
                    "Ingresa un nombre de usuario."
                }

                require(correo.isNotBlank()) {
                    "Ingresa un correo electrónico."
                }

                require(password.length >= 8) {
                    "La contraseña debe tener al menos 8 caracteres."
                }

                val hash = generarHashPassword(password)

                val administrador = UsuarioEntity(
                    nombres = nombres.trim(),
                    apellidos = apellidos.trim(),
                    nombreUsuario = nombreUsuario.trim(),
                    correo = correo.trim(),
                    passwordHash = hash,
                    rol = "ADMINISTRADOR",
                    telefono = telefono.trim(),
                    activo = true,
                    supervisorId = null
                )

                val nuevoId =
                    repository.insertarPrimerAdministrador(administrador)

                val administradorCreado =
                    administrador.copy(id = nuevoId)

                _usuarioAutenticado.value = administradorCreado
                _requierePrimerAdministrador.value = false

                _mensaje.value =
                    "Administrador creado correctamente."

            } catch (e: Exception) {
                _mensaje.value =
                    e.message
                        ?: "No se pudo crear el administrador."
            } finally {
                _creacionInicialCargando.value = false
            }
        }
    }

    // =================================================
    // REGISTRAR USUARIO
    // =================================================

    fun registrarUsuario(usuario: UsuarioEntity, password: String) {
        viewModelScope.launch {
            try {
                require(password.length >= 8) { "La contraseña debe tener al menos 8 caracteres." }
                val response = RetrofitClient.usuarioApi.crear(
                    UsuarioCrearRequestDto(
                        nombres = usuario.nombres,
                        apellidos = usuario.apellidos,
                        nombreUsuario = usuario.nombreUsuario,
                        correo = usuario.correo,
                        password = password,
                        rol = usuario.rol,
                        telefono = usuario.telefono,
                        supervisorId = usuario.supervisorId
                    )
                ).bodyOrThrow("No se pudo crear el usuario en el servidor")
                appContainer.guardarUsuarioDesdeApi(response)
                _mensaje.value = "Usuario registrado correctamente."
            } catch (e: Exception) {
                _mensaje.value = "No se pudo registrar el usuario: ${e.message}"
            }
        }
    }

    // =================================================
    // ACTUALIZAR USUARIO
    // =================================================

    fun actualizarUsuario(usuario: UsuarioEntity) {
        viewModelScope.launch {
            try {
                repository.actualizar(usuario)

                _mensaje.value =
                    "Usuario actualizado correctamente."

            } catch (e: Exception) {
                _mensaje.value =
                    "Error al actualizar: ${e.message}"
            }
        }
    }

    // =================================================
    // DESACTIVAR USUARIO
    // =================================================

    fun desactivarUsuario(id: Long) {
        viewModelScope.launch {
            try {
                repository.desactivarUsuario(id)

                if (_usuarioAutenticado.value?.id == id) {
                    cerrarSesion()
                }

                _mensaje.value = "Usuario desactivado."

            } catch (e: Exception) {
                _mensaje.value =
                    "No se pudo desactivar el usuario."
            }
        }
    }

    // =================================================
    // ACTIVAR USUARIO
    // =================================================

    fun activarUsuario(id: Long) {
        viewModelScope.launch {
            try {
                repository.activarUsuario(id)

                _mensaje.value = "Usuario reactivado."

            } catch (e: Exception) {
                _mensaje.value =
                    "No se pudo reactivar el usuario."
            }
        }
    }

    // =================================================
    // GENERAR HASH DE CONTRASEÑA
    // =================================================

    fun generarHashPassword(password: String): String {

        require(password.length >= 8) {
            "La contraseña debe tener al menos 8 caracteres."
        }

        val salt = ByteArray(16)
        SecureRandom().nextBytes(salt)

        val iterations = 210_000

        val spec = PBEKeySpec(
            password.toCharArray(),
            salt,
            iterations,
            256
        )

        val hash = try {
            SecretKeyFactory
                .getInstance("PBKDF2WithHmacSHA1")
                .generateSecret(spec)
                .encoded
        } finally {
            spec.clearPassword()
        }

        val saltEncoded = Base64.encodeToString(
            salt,
            Base64.NO_WRAP
        )

        val hashEncoded = Base64.encodeToString(
            hash,
            Base64.NO_WRAP
        )

        return "pbkdf2\$$iterations\$$saltEncoded\$$hashEncoded"
    }

    // =================================================
    // VERIFICAR CONTRASEÑA
    // =================================================

    private fun verificarPassword(
        password: String,
        passwordHash: String
    ): Boolean {

        return try {
            val partes = passwordHash.split("\$")

            if (partes.size != 4 || partes[0] != "pbkdf2") {
                return false
            }

            val iterations = partes[1].toInt()

            if (iterations !in 100_000..1_000_000) {
                return false
            }

            val salt = Base64.decode(
                partes[2],
                Base64.NO_WRAP
            )

            val hashGuardado = Base64.decode(
                partes[3],
                Base64.NO_WRAP
            )

            val spec = PBEKeySpec(
                password.toCharArray(),
                salt,
                iterations,
                hashGuardado.size * 8
            )

            val hashCalculado = try {
                SecretKeyFactory
                    .getInstance("PBKDF2WithHmacSHA1")
                    .generateSecret(spec)
                    .encoded
            } finally {
                spec.clearPassword()
            }

            MessageDigest.isEqual(
                hashGuardado,
                hashCalculado
            )

        } catch (e: Exception) {
            false
        }
    }

    // =================================================
    // INICIAR SESIÓN
    // =================================================

    fun iniciarSesion(nombreUsuario: String, password: String) {
        if (_loginCargando.value) return
        viewModelScope.launch {
            _loginCargando.value = true
            _errorLogin.value = null
            try {
                require(nombreUsuario.isNotBlank() && password.isNotBlank()) {
                    "Completa todos los campos."
                }
                val usuario = appContainer.autenticar(nombreUsuario, password)
                _usuarioAutenticado.value = usuario
                _requierePrimerAdministrador.value = false
            } catch (e: Exception) {
                _errorLogin.value = e.message?.takeIf { it.isNotBlank() }
                    ?: "No fue posible iniciar sesión. Comprueba el backend y tus credenciales."
            } finally {
                _loginCargando.value = false
            }
        }
    }

    // =================================================
    // CERRAR SESIÓN
    // =================================================

    fun cerrarSesion() {
        appContainer.cerrarSesion()
        _usuarioAutenticado.value = null
        _errorLogin.value = null
    }

    fun cambiarPassword(id: Long, nuevaPassword: String) {
        viewModelScope.launch {
            try {
                require(nuevaPassword.length >= 8) { "La contraseña debe tener al menos 8 caracteres." }
                appContainer.cambiarPassword(id, nuevaPassword)
                _mensaje.value = "Contraseña actualizada en el servidor."
            } catch (e: Exception) {
                _mensaje.value = e.message ?: "No se pudo actualizar la contraseña."
            }
        }
    }

    // =================================================
    // ACTUALIZAR CONTRASEÑA
    // =================================================

    fun actualizarPassword(
        id: Long,
        nuevoHash: String
    ) {
        viewModelScope.launch {
            try {
                require(nuevoHash.startsWith("pbkdf2\$")) {
                    "La contraseña debe estar protegida."
                }

                repository.actualizarPassword(
                    id,
                    nuevoHash
                )

                _mensaje.value =
                    "Contraseña actualizada."

            } catch (e: Exception) {
                _mensaje.value =
                    "No se pudo actualizar la contraseña."
            }
        }
    }

    fun limpiarMensaje() {
        _mensaje.value = null
        _errorLogin.value = null
    }
}
