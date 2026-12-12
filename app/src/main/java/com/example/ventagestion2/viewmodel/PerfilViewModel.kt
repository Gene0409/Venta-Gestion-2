
package com.example.ventagestion2.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ventagestion2.VentaGestionApp
import com.example.ventagestion2.data.local.entity.UsuarioEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class PerfilUiState(
    val usuario: UsuarioEntity? = null,
    val nombres: String = "",
    val apellidos: String = "",
    val correo: String = "",
    val telefono: String = "",
    val cargando: Boolean = false,
    val guardando: Boolean = false,
    val mensaje: String? = null,
    val error: String? = null
)

class PerfilViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val usuarioRepository =
        (application as VentaGestionApp).appContainer.usuarioRepository

    private val _estado = MutableStateFlow(PerfilUiState())
    val estado: StateFlow<PerfilUiState> = _estado.asStateFlow()

    fun cargarPerfil(usuarioId: Long) {
        viewModelScope.launch {
            _estado.value = _estado.value.copy(
                cargando = true,
                error = null,
                mensaje = null
            )

            try {
                val usuario = usuarioRepository.obtenerPorId(usuarioId)

                if (usuario == null) {
                    _estado.value = PerfilUiState(
                        error = "No se encontró la información del usuario."
                    )
                } else {
                    _estado.value = PerfilUiState(
                        usuario = usuario,
                        nombres = usuario.nombres,
                        apellidos = usuario.apellidos,
                        correo = usuario.correo,
                        telefono = usuario.telefono.orEmpty(),
                        cargando = false
                    )
                }
            } catch (e: Exception) {
                _estado.value = _estado.value.copy(
                    cargando = false,
                    error = "No fue posible cargar el perfil."
                )
            }
        }
    }

    fun actualizarNombres(valor: String) {
        _estado.value = _estado.value.copy(nombres = valor)
    }

    fun actualizarApellidos(valor: String) {
        _estado.value = _estado.value.copy(apellidos = valor)
    }

    fun actualizarCorreo(valor: String) {
        _estado.value = _estado.value.copy(correo = valor)
    }

    fun actualizarTelefono(valor: String) {
        _estado.value = _estado.value.copy(telefono = valor)
    }

    fun guardarCambios() {
        val actual = _estado.value
        val usuario = actual.usuario ?: return

        if (actual.nombres.isBlank()) {
            _estado.value = actual.copy(
                error = "Ingresa tus nombres."
            )
            return
        }

        if (actual.apellidos.isBlank()) {
            _estado.value = actual.copy(
                error = "Ingresa tus apellidos."
            )
            return
        }

        if (actual.correo.isBlank() ||
            !android.util.Patterns.EMAIL_ADDRESS
                .matcher(actual.correo.trim())
                .matches()
        ) {
            _estado.value = actual.copy(
                error = "Ingresa un correo electrónico válido."
            )
            return
        }

        if (actual.guardando) return

        viewModelScope.launch {
            _estado.value = _estado.value.copy(
                guardando = true,
                error = null,
                mensaje = null
            )

            try {
                val usuarioActualizado = usuario.copy(
                    nombres = actual.nombres.trim(),
                    apellidos = actual.apellidos.trim(),
                    correo = actual.correo.trim(),
                    telefono = actual.telefono.trim()
                )

                usuarioRepository.actualizar(usuarioActualizado)

                val usuarioGuardado =
                    usuarioRepository.obtenerPorId(usuario.id)
                        ?: usuarioActualizado

                _estado.value = PerfilUiState(
                    usuario = usuarioGuardado,
                    nombres = usuarioGuardado.nombres,
                    apellidos = usuarioGuardado.apellidos,
                    correo = usuarioGuardado.correo,
                    telefono = usuarioGuardado.telefono.orEmpty(),
                    mensaje = "Perfil actualizado correctamente."
                )
            } catch (e: Exception) {
                _estado.value = _estado.value.copy(
                    guardando = false,
                    error = "No fue posible actualizar el perfil."
                )
            }
        }
    }

    fun limpiarMensajes() {
        _estado.value = _estado.value.copy(
            mensaje = null,
            error = null
        )
    }
}
