
package com.example.ventagestion2.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ventagestion2.domain.model.Convenio
import com.example.ventagestion2.domain.repository.ConvenioRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ConvenioViewModel(
    private val repository: ConvenioRepository
) : ViewModel() {

    private val _convenios = MutableStateFlow<List<Convenio>>(emptyList())
    val convenios: StateFlow<List<Convenio>> = _convenios.asStateFlow()

    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando.asStateFlow()

    private val _mensajeError = MutableStateFlow<String?>(null)
    val mensajeError: StateFlow<String?> = _mensajeError.asStateFlow()

    init {
        cargarConvenios()
    }

    fun cargarConvenios() {
        viewModelScope.launch {
            _cargando.value = true
            _mensajeError.value = null

            try {
                _convenios.value = repository.obtenerConvenios()
            } catch (e: Exception) {
                _mensajeError.value =
                    e.message ?: "No se pudieron cargar los convenios."
            } finally {
                _cargando.value = false
            }
        }
    }

    fun buscarConvenios(texto: String) {
        viewModelScope.launch {
            try {
                _convenios.value = repository.buscarConvenios(texto)
                _mensajeError.value = null
            } catch (e: Exception) {
                _mensajeError.value =
                    e.message ?: "Error al buscar convenios."
            }
        }
    }

    fun filtrarPorCategoria(categoria: String) {
        viewModelScope.launch {
            try {
                _convenios.value =
                    repository.obtenerPorCategoria(categoria)
                _mensajeError.value = null
            } catch (e: Exception) {
                _mensajeError.value =
                    e.message ?: "Error al filtrar convenios."
            }
        }
    }

    fun limpiarBusqueda() {
        cargarConvenios()
    }

    fun limpiarError() {
        _mensajeError.value = null
    }
}
