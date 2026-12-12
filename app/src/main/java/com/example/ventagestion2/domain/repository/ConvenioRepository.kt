
package com.example.ventagestion2.domain.repository

import com.example.ventagestion2.domain.model.Convenio

interface ConvenioRepository {

    // Obtener todos los convenios activos.
    suspend fun obtenerConvenios(): List<Convenio>

    // Buscar un convenio por su identificador.
    suspend fun obtenerPorId(id: String): Convenio?

    // Buscar convenios por nombre, categoría o descripción.
    suspend fun buscarConvenios(texto: String): List<Convenio>

    // Filtrar convenios por categoría.
    suspend fun obtenerPorCategoria(
        categoria: String
    ): List<Convenio>

    // Consultar convenios desde el servicio remoto.
    suspend fun obtenerConveniosRemotos(): List<Convenio>
}
