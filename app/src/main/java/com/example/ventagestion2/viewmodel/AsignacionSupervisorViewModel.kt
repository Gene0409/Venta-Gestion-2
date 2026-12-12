
package com.example.ventagestion2.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ventagestion2.VentaGestionApp
import com.example.ventagestion2.data.local.entity.UsuarioEntity
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AsignacionSupervisorViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository =
        (application as VentaGestionApp)
            .appContainer.usuarioRepository

    private val _supervisores =
        MutableStateFlow<List<UsuarioEntity>>(emptyList())
    val supervisores: StateFlow<List<UsuarioEntity>> =
        _supervisores.asStateFlow()

    private val _vendedoresSinSupervisor =
        MutableStateFlow<List<UsuarioEntity>>(emptyList())
    val vendedoresSinSupervisor: StateFlow<List<UsuarioEntity>> =
        _vendedoresSinSupervisor.asStateFlow()

    private val _vendedoresAsignados =
        MutableStateFlow<List<UsuarioEntity>>(emptyList())
    val vendedoresAsignados: StateFlow<List<UsuarioEntity>> =
        _vendedoresAsignados.asStateFlow()

    private val _supervisorSeleccionado =
        MutableStateFlow<Long?>(null)
    val supervisorSeleccionado: StateFlow<Long?> =
        _supervisorSeleccionado.asStateFlow()

    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje.asStateFlow()

    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando.asStateFlow()

    private var supervisoresJob: Job? = null
    private var vendedoresSinSupervisorJob: Job? = null
    private var vendedoresAsignadosJob: Job? = null

    init {
        cargarDatos()
    }

    fun cargarDatos() {
        supervisoresJob?.cancel()
        vendedoresSinSupervisorJob?.cancel()

        supervisoresJob = viewModelScope.launch {
            repository.obtenerPorRol("SUPERVISOR").collect { lista ->
                _supervisores.value = lista

                val seleccionado = _supervisorSeleccionado.value

                if (seleccionado != null &&
                    lista.none { it.id == seleccionado }
                ) {
                    _supervisorSeleccionado.value = null
                    _vendedoresAsignados.value = emptyList()
                    vendedoresAsignadosJob?.cancel()
                }

                if (_supervisorSeleccionado.value == null &&
                    lista.isNotEmpty()
                ) {
                    seleccionarSupervisor(lista.first().id)
                }
            }
        }

        vendedoresSinSupervisorJob = viewModelScope.launch {
            repository.obtenerVendedoresSinSupervisor().collect { lista ->
                _vendedoresSinSupervisor.value = lista
            }
        }
    }

    fun seleccionarSupervisor(supervisorId: Long) {
        if (supervisorId <= 0) return

        _supervisorSeleccionado.value = supervisorId

        vendedoresAsignadosJob?.cancel()

        vendedoresAsignadosJob = viewModelScope.launch {
            repository.obtenerVendedoresAsignados(supervisorId)
                .collect { lista ->
                    _vendedoresAsignados.value = lista
                }
        }
    }

    fun asignarVendedor(
        vendedorId: Long,
        supervisorId: Long
    ) {
        if (_cargando.value) return

        viewModelScope.launch {
            _cargando.value = true
            _mensaje.value = null

            try {
                require(vendedorId > 0 && supervisorId > 0) {
                    "Debes seleccionar un vendedor y un supervisor válidos."
                }

                repository.asignarSupervisor(
                    vendedorId = vendedorId,
                    supervisorId = supervisorId
                )

                _mensaje.value =
                    "Vendedor asignado correctamente."

            } catch (e: Exception) {
                _mensaje.value =
                    e.message ?: "No se pudo asignar el vendedor."
            } finally {
                _cargando.value = false
            }
        }
    }

    fun quitarAsignacion(vendedorId: Long) {
        if (_cargando.value) return

        viewModelScope.launch {
            _cargando.value = true
            _mensaje.value = null

            try {
                require(vendedorId > 0) {
                    "El vendedor seleccionado no es válido."
                }

                repository.quitarSupervisor(vendedorId)

                _mensaje.value =
                    "Asignación eliminada correctamente."

            } catch (e: Exception) {
                _mensaje.value =
                    e.message ?: "No se pudo quitar la asignación."
            } finally {
                _cargando.value = false
            }
        }
    }

    fun limpiarMensaje() {
        _mensaje.value = null
    }
}
