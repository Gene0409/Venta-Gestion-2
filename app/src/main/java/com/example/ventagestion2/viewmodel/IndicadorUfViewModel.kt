package com.example.ventagestion2.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ventagestion2.data.remote.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class IndicadorUfUiState(
    val valorPesos: Double? = null,
    val fecha: String? = null,
    val cargando: Boolean = false,
    val error: String? = null
)

class IndicadorUfViewModel(application: Application) : AndroidViewModel(application) {
    private val _estado = MutableStateFlow(IndicadorUfUiState())
    val estado: StateFlow<IndicadorUfUiState> = _estado.asStateFlow()

    fun cargar() {
        if (_estado.value.cargando) return
        viewModelScope.launch {
            _estado.value = _estado.value.copy(cargando = true, error = null)
            try {
                val respuesta = RetrofitClient.indicadorExternoApi.obtenerUf()
                if (!respuesta.isSuccessful) {
                    throw IllegalStateException("Mindicador respondió HTTP ${respuesta.code()}")
                }
                val serie = respuesta.body()?.serie.orEmpty()
                val ultimo = serie.maxByOrNull { it.fecha.take(10) }
                    ?: throw IllegalStateException("La API externa no entregó valores de UF")
                _estado.value = IndicadorUfUiState(
                    valorPesos = ultimo.valor,
                    fecha = ultimo.fecha.take(10),
                    cargando = false
                )
            } catch (error: Exception) {
                _estado.value = _estado.value.copy(
                    cargando = false,
                    error = error.message ?: "No fue posible consultar Mindicador"
                )
            }
        }
    }
}
