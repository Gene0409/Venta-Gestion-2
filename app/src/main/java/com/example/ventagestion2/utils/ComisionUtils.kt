package com.example.ventagestion2.utils

import java.text.NumberFormat
import java.util.Locale

object ComisionUtils {

    // Comisión académica simulada del 5%.
    fun calcularComision(
        montoVenta: Long,
        porcentaje: Double = 5.0
    ): Long {
        if (montoVenta <= 0L || porcentaje <= 0.0) return 0L

        return (montoVenta * porcentaje / 100.0).toLong()
    }

    fun calcularMontoNeto(
        montoVenta: Long,
        porcentaje: Double = 5.0
    ): Long {
        return montoVenta - calcularComision(montoVenta, porcentaje)
    }

    fun calcularTotalComisiones(
        montosAprobados: List<Long>,
        porcentaje: Double = 5.0
    ): Long {
        return montosAprobados.sumOf {
            calcularComision(it, porcentaje)
        }
    }

    fun formatearPesos(monto: Long): String {
        return NumberFormat.getCurrencyInstance(
            Locale("es", "CL")
        ).format(monto)
    }
}