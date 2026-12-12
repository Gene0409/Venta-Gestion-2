package com.example.ventagestion2

import com.example.ventagestion2.utils.CurrencyUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CurrencyUtilsTest {

    @Test
    fun conviertePesosChilenosConSeparadorDeMiles() {
        assertEquals(12500.0, CurrencyUtils.convertirANumero("$ 12.500")!!, 0.0)
    }

    @Test
    fun convierteTextoConPrefijoClp() {
        assertEquals(25000.0, CurrencyUtils.convertirANumero("CLP 25.000")!!, 0.0)
    }

    @Test
    fun devuelveNullCuandoElTextoNoEsUnMonto() {
        assertNull(CurrencyUtils.convertirANumero("monto inválido"))
    }
}
