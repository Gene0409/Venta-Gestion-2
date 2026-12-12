
package com.example.ventagestion2.data.repository

import com.example.ventagestion2.data.remote.ConvenioApi
import com.example.ventagestion2.domain.model.CatalogoConvenios
import com.example.ventagestion2.domain.model.Convenio
import com.example.ventagestion2.domain.repository.ConvenioRepository

class ConvenioRepositoryImpl(
    private val convenioApi: ConvenioApi
) : ConvenioRepository {

    override suspend fun obtenerConvenios(): List<Convenio> {
        return obtenerConveniosRemotos()
    }

    override suspend fun obtenerPorId(id: String): Convenio? {
        return obtenerConvenios().firstOrNull { it.id == id }
            ?: CatalogoConvenios.obtenerPorId(id)
    }

    override suspend fun buscarConvenios(
        texto: String
    ): List<Convenio> {
        return obtenerConvenios().filter {
            it.nombre.contains(texto, true) || it.categoria.contains(texto, true) || it.descripcion.contains(texto, true)
        }
    }

    override suspend fun obtenerPorCategoria(
        categoria: String
    ): List<Convenio> {
        return obtenerConvenios().filter { it.categoria.equals(categoria, true) }
    }

    override suspend fun obtenerConveniosRemotos(): List<Convenio> {
        return try {
            val respuesta = convenioApi.obtenerConvenios()

            if (respuesta.isSuccessful) {
                respuesta.body().orEmpty()
            } else {
                CatalogoConvenios.obtenerActivos()
            }
        } catch (e: Exception) {
            CatalogoConvenios.obtenerActivos()
        }
    }
}
