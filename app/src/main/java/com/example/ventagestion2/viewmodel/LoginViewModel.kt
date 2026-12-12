
package com.example.ventagestion2.viewmodel

import android.app.Application
import android.util.Base64
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ventagestion2.VentaGestionApp
import com.example.ventagestion2.data.local.entity.UsuarioEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

class LoginViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val usuarioRepository =
        (application as VentaGestionApp).appContainer.usuarioRepository

    private val _usuarioAutenticado =
        MutableStateFlow<UsuarioEntity?>(null)
    val usuarioAutenticado: StateFlow<UsuarioEntity?> =
        _usuarioAutenticado.asStateFlow()

    private val _errorLogin = MutableStateFlow<String?>(null)
    val errorLogin: StateFlow<String?> =
        _errorLogin.asStateFlow()

    private val _loginCargando = MutableStateFlow(false)
    val loginCargando: StateFlow<Boolean> =
        _loginCargando.asStateFlow()

    fun iniciarSesion(
        nombreUsuario: String,
        password: String
    ) {
        if (nombreUsuario.isBlank() || password.isBlank()) {
            _errorLogin.value = "Ingresa tu usuario y contraseña."
            return
        }

        if (_loginCargando.value) return

        viewModelScope.launch {
            _loginCargando.value = true
            _errorLogin.value = null

            try {
                val usuario = usuarioRepository.obtenerPorNombreUsuario(
                    nombreUsuario.trim()
                )

                when {
                    usuario == null -> {
                        _errorLogin.value =
                            "El usuario o la contraseña son incorrectos."
                    }

                    !usuario.activo -> {
                        _errorLogin.value =
                            "Tu cuenta está desactivada. Contacta al administrador."
                    }

                    !verificarPassword(password, usuario.passwordHash) -> {
                        _errorLogin.value =
                            "El usuario o la contraseña son incorrectos."
                    }

                    else -> {
                        _usuarioAutenticado.value = usuario
                    }
                }
            } catch (e: Exception) {
                _errorLogin.value =
                    "No fue posible iniciar sesión. Inténtalo nuevamente."
            } finally {
                _loginCargando.value = false
            }
        }
    }

    fun cerrarSesion() {
        _usuarioAutenticado.value = null
        _errorLogin.value = null
    }

    fun limpiarError() {
        _errorLogin.value = null
    }

    private fun verificarPassword(
        password: String,
        passwordHash: String
    ): Boolean {
        return try {
            val partes = passwordHash.split("$")

            if (partes.size != 4 || partes[0] != "pbkdf2") {
                return false
            }

            val iteraciones = partes[1].toInt()
            val salt = Base64.decode(partes[2], Base64.DEFAULT)
            val hashEsperado = Base64.decode(partes[3], Base64.DEFAULT)

            val especificacion = PBEKeySpec(
                password.toCharArray(),
                salt,
                iteraciones,
                hashEsperado.size * 8
            )

            val factory = SecretKeyFactory.getInstance(
                "PBKDF2WithHmacSHA1"
            )

            val hashCalculado = factory
                .generateSecret(especificacion)
                .encoded

            especificacion.clearPassword()

            hashCalculado.contentEquals(hashEsperado)
        } catch (e: Exception) {
            false
        }
    }
}
