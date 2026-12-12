
package com.example.ventagestion2.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DateUtils {

    private val localeChile = Locale("es", "CL")

    fun formatearFecha(timestamp: Long): String {
        return formatear(timestamp, "dd/MM/yyyy")
    }

    fun formatearFechaHora(timestamp: Long): String {
        return formatear(timestamp, "dd/MM/yyyy HH:mm")
    }

    fun formatearHora(timestamp: Long): String {
        return formatear(timestamp, "HH:mm")
    }

    fun formatearFechaLarga(timestamp: Long): String {
        return formatear(timestamp, "EEEE dd 'de' MMMM 'de' yyyy")
    }

    fun obtenerFechaActual(): String {
        return formatearFecha(System.currentTimeMillis())
    }

    fun obtenerFechaHoraActual(): String {
        return formatearFechaHora(System.currentTimeMillis())
    }

    private fun formatear(
        timestamp: Long,
        patron: String
    ): String {
        return try {
            SimpleDateFormat(patron, localeChile)
                .format(Date(timestamp))
        } catch (e: Exception) {
            "Fecha no disponible"
        }
    }
}
