package com.example.ventagestion2

import com.example.ventagestion2.domain.model.CatalogoConvenios
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CatalogoConveniosTest {

    @Test
    fun devuelveConveniosActivos() {
        val convenios = CatalogoConvenios.obtenerActivos()

        assertTrue(convenios.isNotEmpty())
        assertTrue(convenios.all { it.activo })
    }

    @Test
    fun filtraConveniosPorCategoriaSinDistinguirMayusculas() {
        val convenios = CatalogoConvenios.obtenerPorCategoria("dental")

        assertEquals(1, convenios.size)
        assertEquals("Plan dental familiar", convenios.first().nombre)
    }

    @Test
    fun buscaConveniosPorNombre() {
        val convenios = CatalogoConvenios.buscar("veterinaria")

        assertEquals(1, convenios.size)
        assertEquals("VET-001", convenios.first().id)
    }

    @Test
    fun obtieneConvenioPorIdActivo() {
        assertNotNull(CatalogoConvenios.obtenerPorId("DENT-001"))
        assertNull(CatalogoConvenios.obtenerPorId("NO-EXISTE"))
    }
}
