
package com.example.ventagestion2.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ventagestion2.VentaGestionApp
import com.example.ventagestion2.data.local.entity.UsuarioEntity
import com.example.ventagestion2.data.local.entity.VentaEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ReporteUiState(
    val ventas: List<VentaEntity> = emptyList(),
    val totalVentas: Int = 0,
    val ventasAprobadas: Int = 0,
    val ventasPendientes: Int = 0,
    val ventasObservadas: Int = 0,
    val ventasRechazadas: Int = 0,
    val montoTotalAprobado: Double = 0.0,
    val cargando: Boolean = false,
    val error: String? = null
)

class ReportesViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val ventaRepository =
        (application as VentaGestionApp).appContainer.ventaRepository

    private val _reporte = MutableStateFlow(ReporteUiState())
    val reporte: StateFlow<ReporteUiState> = _reporte.asStateFlow()

    fun cargarReportes(usuario: UsuarioEntity) {
        val rol = usuario.rol.trim().uppercase()

        if (rol == "VENDEDOR") {
            _reporte.value = ReporteUiState(
                error = "No tienes permisos para consultar reportes generales."
            )
            return
        }

        viewModelScope.launch {
            _reporte.value = _reporte.value.copy(
                cargando = true,
                error = null
            )

            try {
                val flujoVentas = when (rol) {
                    "ADMINISTRADOR", "ADMIN" ->
                        ventaRepository.obtenerTodas()

                    "SUPERVISOR", "ENCARGADO" ->
                        ventaRepository.obtenerPorSupervisor(usuario.id)

                    else -> {
                        _reporte.value = ReporteUiState(
                            error = "Tu rol no tiene acceso a los reportes."
                        )
                        return@launch
                    }
                }

                flujoVentas.collect { ventas ->
                    val aprobadas = ventas.filter {
                        it.estado.equals("APROBADA", ignoreCase = true)
                    }

                    _reporte.value = ReporteUiState(
                        ventas = ventas,
                        totalVentas = ventas.size,
                        ventasAprobadas = aprobadas.size,
                        ventasPendientes = ventas.count {
                            it.estado.equals("ENVIADA", ignoreCase = true)
                        },
                        ventasObservadas = ventas.count {
                            it.estado.equals("OBSERVADA", ignoreCase = true)
                        },
                        ventasRechazadas = ventas.count {
                            it.estado.equals("RECHAZADA", ignoreCase = true)
                        },
                        montoTotalAprobado = aprobadas.sumOf {
                            it.montoTotal.toDouble()
                        },
                        cargando = false
                    )
                }
            } catch (e: Exception) {
                _reporte.value = ReporteUiState(
                    cargando = false,
                    error = "No se pudieron cargar los reportes."
                )
            }
        }
    }

    fun limpiarReporte() {
        _reporte.value = ReporteUiState()
    }
}
