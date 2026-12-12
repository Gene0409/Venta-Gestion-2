
package com.example.ventagestion2.utils

import java.text.NumberFormat
import java.util.Locale

object CurrencyUtils {

    private val localeChile = Locale("es", "CL")

    fun formatear(monto: Double): String {
        return try {
            NumberFormat.getCurrencyInstance(localeChile).apply {
                maximumFractionDigits = 0
                minimumFractionDigits = 0
            }.format(monto)
        } catch (e: Exception) {
            "$ " + monto.toLong()
        }
    }

    fun formatear(monto: Long): String {
        return formatear(monto.toDouble())
    }

    fun formatear(monto: Int): String {
        return formatear(monto.toDouble())
    }

    fun formatearSinSimbolo(monto: Double): String {
        return try {
            NumberFormat.getNumberInstance(localeChile).apply {
                maximumFractionDigits = 0
                minimumFractionDigits = 0
            }.format(monto)
        } catch (e: Exception) {
            monto.toLong().toString()
        }
    }

    fun convertirANumero(valor: String): Double? {
        val limpio = valor
            .replace("$", "")
            .replace("CLP", "", ignoreCase = true)
            .replace(".", "")
            .replace(",", ".")
            .trim()

        return limpio.toDoubleOrNull()
    }
}
