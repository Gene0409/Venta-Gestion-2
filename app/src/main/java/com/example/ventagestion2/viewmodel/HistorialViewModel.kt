
package com.example.ventagestion2.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ventagestion2.VentaGestionApp
import com.example.ventagestion2.data.local.entity.HistorialEntity
import com.example.ventagestion2.domain.repository.HistorialRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HistorialViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository: HistorialRepository =
        (application as VentaGestionApp)
            .appContainer.historialRepository

    private val _historial =
        MutableStateFlow<List<HistorialEntity>>(emptyList())

    val historial: StateFlow<List<HistorialEntity>> =
        _historial.asStateFlow()

    private val _cantidadRegistros = MutableStateFlow(0)

    val cantidadRegistros: StateFlow<Int> =
        _cantidadRegistros.asStateFlow()

    private val _ultimoMovimiento =
        MutableStateFlow<HistorialEntity?>(null)

    val ultimoMovimiento: StateFlow<HistorialEntity?> =
        _ultimoMovimiento.asStateFlow()

    private val _mensaje = MutableStateFlow<String?>(null)

    val mensaje: StateFlow<String?> =
        _mensaje.asStateFlow()

    private var consultaJob: Job? = null

    init {
        viewModelScope.launch {
            repository.contarRegistros().collect { cantidad ->
                _cantidadRegistros.value = cantidad
            }
        }
    }

    private fun observarConsulta(
        consulta: Flow<List<HistorialEntity>>
    ) {
        consultaJob?.cancel()

        consultaJob = viewModelScope.launch {
            consulta.collect { registros ->
                _historial.value = registros
            }
        }
    }

    fun registrarAccion(
        ventaId: Long,
        usuarioId: Long,
        accion: String,
        detalle: String
    ) {
        viewModelScope.launch {
            try {
                require(ventaId > 0) {
                    "La venta indicada no es válida."
                }

                require(usuarioId > 0) {
                    "El usuario indicado no es válido."
                }

                require(accion.isNotBlank()) {
                    "La acción es obligatoria."
                }

                require(detalle.isNotBlank()) {
                    "El detalle es obligatorio."
                }

                repository.insertar(
                    HistorialEntity(
                        ventaId = ventaId,
                        usuarioId = usuarioId,
                        accion = accion.trim(),
                        detalle = detalle.trim()
                    )
                )

                _mensaje.value =
                    "Acción registrada en el historial."

            } catch (e: Exception) {
                _mensaje.value =
                    "Error al registrar: ${e.message ?: "Error desconocido"}"
            }
        }
    }

    suspend fun sincronizar() {
        try {
            repository.sincronizar()
        } catch (e: Exception) {
            _mensaje.value = "No se pudo sincronizar el historial: ${e.message}"
            throw e
        }
    }

    fun consultarUltimoMovimiento(ventaId: Long) {
        viewModelScope.launch {
            try {
                _ultimoMovimiento.value =
                    repository.obtenerUltimoMovimiento(ventaId)
            } catch (e: Exception) {
                _mensaje.value =
                    "No se pudo consultar el historial."
            }
        }
    }

    fun consultarPorVenta(ventaId: Long) {
        observarConsulta(repository.obtenerPorVenta(ventaId))
    }

    fun consultarPorUsuario(usuarioId: Long) {
        observarConsulta(repository.obtenerPorUsuario(usuarioId))
    }

    fun consultarPorAccion(accion: String) {
        observarConsulta(repository.obtenerPorAccion(accion))
    }

    fun consultarPorPeriodo(
        fechaInicio: Long,
        fechaFin: Long
    ) {
        observarConsulta(
            repository.obtenerPorPeriodo(fechaInicio, fechaFin)
        )
    }

    fun mostrarTodo() {
        observarConsulta(repository.obtenerTodo())
    }

    fun limpiarMensaje() {
        _mensaje.value = null
    }
}
