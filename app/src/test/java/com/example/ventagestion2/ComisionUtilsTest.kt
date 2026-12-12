package com.example.ventagestion2

import com.example.ventagestion2.utils.ComisionUtils
import org.junit.Assert.assertEquals
import org.junit.Test

class ComisionUtilsTest {

    @Test
    fun calculaComisionDelCincoPorCiento() {
        assertEquals(500L, ComisionUtils.calcularComision(10_000L))
    }

    @Test
    fun calculaMontoNetoDescontandoComision() {
        assertEquals(9_500L, ComisionUtils.calcularMontoNeto(10_000L))
    }

    @Test
    fun noCalculaComisionParaMontosNoPositivos() {
        assertEquals(0L, ComisionUtils.calcularComision(0L))
        assertEquals(0L, ComisionUtils.calcularComision(-2_000L))
    }
}
