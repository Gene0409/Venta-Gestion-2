
package com.example.ventagestion2.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ventagestion2.VentaGestionApp
import com.example.ventagestion2.data.local.entity.VentaEntity
import com.example.ventagestion2.domain.repository.VentaRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class VentaViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository: VentaRepository =
        (application as VentaGestionApp)
            .appContainer.ventaRepository

    private val _ventas =
        MutableStateFlow<List<VentaEntity>>(emptyList())
    val ventas: StateFlow<List<VentaEntity>> =
        _ventas.asStateFlow()

    private val _ventasVendedor =
        MutableStateFlow<List<VentaEntity>>(emptyList())
    val ventasVendedor: StateFlow<List<VentaEntity>> =
        _ventasVendedor.asStateFlow()

    private val _ventasSupervisor =
        MutableStateFlow<List<VentaEntity>>(emptyList())
    val ventasSupervisor: StateFlow<List<VentaEntity>> =
        _ventasSupervisor.asStateFlow()

    private val _ventasPendientes =
        MutableStateFlow<List<VentaEntity>>(emptyList())
    val ventasPendientes: StateFlow<List<VentaEntity>> =
        _ventasPendientes.asStateFlow()

    private val _ventasPendientesSupervisor =
        MutableStateFlow<List<VentaEntity>>(emptyList())
    val ventasPendientesSupervisor: StateFlow<List<VentaEntity>> =
        _ventasPendientesSupervisor.asStateFlow()

    private val _ventasObservadas =
        MutableStateFlow<List<VentaEntity>>(emptyList())
    val ventasObservadas: StateFlow<List<VentaEntity>> =
        _ventasObservadas.asStateFlow()

    private val _ventasAprobadas =
        MutableStateFlow<List<VentaEntity>>(emptyList())
    val ventasAprobadas: StateFlow<List<VentaEntity>> =
        _ventasAprobadas.asStateFlow()

    private val _cantidadVentas = MutableStateFlow(0)
    val cantidadVentas: StateFlow<Int> =
        _cantidadVentas.asStateFlow()

    private val _montoTotal = MutableStateFlow(0L)
    val montoTotal: StateFlow<Long> =
        _montoTotal.asStateFlow()

    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> =
        _mensaje.asStateFlow()

    private var todasJob: Job? = null
    private var pendientesJob: Job? = null
    private var observadasJob: Job? = null
    private var aprobadasJob: Job? = null
    private var resumenJob: Job? = null

    private var vendedorJob: Job? = null
    private var supervisorJob: Job? = null
    private var pendientesSupervisorJob: Job? = null

    init {
        cargarDatosGenerales()
    }

    private fun cargarDatosGenerales() {
        todasJob?.cancel()
        todasJob = viewModelScope.launch {
            repository.obtenerTodas().collect { lista ->
                _ventas.value = lista
            }
        }

        pendientesJob?.cancel()
        pendientesJob = viewModelScope.launch {
            repository.obtenerVentasPendientes().collect { lista ->
                _ventasPendientes.value = lista
            }
        }

        observadasJob?.cancel()
        observadasJob = viewModelScope.launch {
            repository.obtenerVentasObservadas().collect { lista ->
                _ventasObservadas.value = lista
            }
        }

        aprobadasJob?.cancel()
        aprobadasJob = viewModelScope.launch {
            repository.obtenerVentasAprobadas().collect { lista ->
                _ventasAprobadas.value = lista
            }
        }

        resumenJob?.cancel()
        resumenJob = viewModelScope.launch {
            repository.contarVentas().collect { cantidad ->
                _cantidadVentas.value = cantidad
            }
        }

        viewModelScope.launch {
            repository.obtenerMontoTotalAprobado().collect { monto ->
                _montoTotal.value = monto ?: 0L
            }
        }
    }

    suspend fun sincronizarAhora(usuarioId: Long, rol: String) {
        repository.sincronizarPara(usuarioId, rol)
    }

    fun cargarVentasVendedor(vendedorId: Long) {
        vendedorJob?.cancel()
        vendedorJob = viewModelScope.launch {
            try { repository.sincronizarPara(vendedorId, "VENDEDOR") }
            catch (e: Exception) { _mensaje.value = "No se pudieron sincronizar tus ventas: ${e.message}" }
            repository.obtenerPorVendedor(vendedorId).collect { lista -> _ventasVendedor.value = lista }
        }
    }

    fun cargarVentasAdministrador(administradorId: Long) {
        vendedorJob?.cancel()
        vendedorJob = viewModelScope.launch {
            try { repository.sincronizarPara(administradorId, "ADMINISTRADOR") }
            catch (e: Exception) { _mensaje.value = "No se pudieron sincronizar las ventas: ${e.message}" }
            repository.obtenerTodas().collect { lista -> _ventas.value = lista }
        }
    }

    fun cargarVentasSupervisor(supervisorId: Long) {
        supervisorJob?.cancel()
        supervisorJob = viewModelScope.launch {
            try { repository.sincronizarPara(supervisorId, "SUPERVISOR") }
            catch (e: Exception) { _mensaje.value = "No se pudieron sincronizar las ventas asignadas: ${e.message}" }
            repository.obtenerPorSupervisor(supervisorId).collect { lista -> _ventasSupervisor.value = lista }
        }
    }

    fun cargarPendientesSupervisor(supervisorId: Long) {
        pendientesSupervisorJob?.cancel()

        pendientesSupervisorJob = viewModelScope.launch {
            repository.obtenerPendientesPorSupervisor(supervisorId)
                .collect { lista ->
                    _ventasPendientesSupervisor.value = lista
                }
        }
    }

    fun registrarVenta(venta: VentaEntity) {
        viewModelScope.launch {
            try {
                repository.insertar(venta)
                _mensaje.value = "Venta registrada correctamente."
            } catch (e: Exception) {
                _mensaje.value =
                    "Error al registrar la venta: ${e.message}"
            }
        }
    }

    fun actualizarVenta(venta: VentaEntity) {
        viewModelScope.launch {
            try {
                repository.actualizar(venta)
                _mensaje.value = "Venta actualizada correctamente."
            } catch (e: Exception) {
                _mensaje.value =
                    "Error al actualizar la venta: ${e.message}"
            }
        }
    }

    fun enviarVenta(ventaId: Long, usuarioId: Long) {
        viewModelScope.launch {
            try {
                val resultado = repository.enviarVenta(
                    ventaId,
                    usuarioId
                )

                _mensaje.value = if (resultado > 0) {
                    "Venta enviada a revisión."
                } else {
                    "No se pudo enviar. Comprueba la asignación del supervisor."
                }
            } catch (e: Exception) {
                _mensaje.value = "Error: ${e.message}"
            }
        }
    }

    fun aprobarVenta(ventaId: Long, supervisorId: Long) {
        viewModelScope.launch {
            try {
                val resultado = repository.aprobarVenta(
                    ventaId,
                    supervisorId
                )

                _mensaje.value = if (resultado > 0) {
                    "Venta aprobada correctamente."
                } else {
                    "No se pudo aprobar esta venta."
                }
            } catch (e: Exception) {
                _mensaje.value = "Error: ${e.message}"
            }
        }
    }

    fun observarVenta(
        ventaId: Long,
        supervisorId: Long,
        observacion: String
    ) {
        viewModelScope.launch {
            try {
                val resultado = repository.observarVenta(
                    ventaId,
                    supervisorId,
                    observacion
                )

                _mensaje.value = if (resultado > 0) {
                    "Venta observada correctamente."
                } else {
                    "No se pudo observar esta venta."
                }
            } catch (e: Exception) {
                _mensaje.value = "Error: ${e.message}"
            }
        }
    }

    fun rechazarVenta(
        ventaId: Long,
        supervisorId: Long,
        motivo: String
    ) {
        viewModelScope.launch {
            try {
                val resultado = repository.rechazarVenta(
                    ventaId,
                    supervisorId,
                    motivo
                )

                _mensaje.value = if (resultado > 0) {
                    "Venta rechazada."
                } else {
                    "No se pudo rechazar esta venta."
                }
            } catch (e: Exception) {
                _mensaje.value = "Error: ${e.message}"
            }
        }
    }

    fun eliminarBorrador(
        ventaId: Long,
        vendedorId: Long,
        onResultado: (Boolean) -> Unit = {}
    ) {
        viewModelScope.launch {
            val eliminado = try {
                val resultado = repository.eliminarBorrador(
                    ventaId,
                    vendedorId
                )

                if (resultado > 0) {
                    _mensaje.value = "Borrador eliminado correctamente."
                    true
                } else {
                    _mensaje.value =
                        "No se pudo eliminar. Verifica que sea un borrador tuyo."
                    false
                }
            } catch (e: Exception) {
                _mensaje.value =
                    "Error al eliminar la venta: ${e.message}"
                false
            }

            onResultado(eliminado)
        }
    }

    fun limpiarMensaje() {
        _mensaje.value = null
    }
}
