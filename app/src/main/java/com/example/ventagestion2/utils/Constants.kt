
package com.example.ventagestion2.utils

object Constants {

    const val APP_NAME = "Venta Gestión"
    const val DATABASE_NAME = "ventagestion_database"

    // Roles de usuario
    object Roles {
        const val ADMINISTRADOR = "ADMINISTRADOR"
        const val SUPERVISOR = "SUPERVISOR"
        const val AUDITOR = "AUDITOR"
        const val VENDEDOR = "VENDEDOR"
    }

    // Estados de las ventas
    object EstadosVenta {
        const val BORRADOR = "BORRADOR"
        const val ENVIADA = "ENVIADA"
        const val APROBADA = "APROBADA"
        const val OBSERVADA = "OBSERVADA"
        const val RECHAZADA = "RECHAZADA"
    }

    // Reglas de validación
    object Validaciones {
        const val MIN_PASSWORD_LENGTH = 8
        const val MIN_USERNAME_LENGTH = 4
        const val MAX_USERNAME_LENGTH = 30
        const val MIN_NOMBRE_LENGTH = 2
        const val MIN_DESCRIPCION_LENGTH = 3
    }

    // Configuración general
    object Configuracion {
        const val MONEDA = "CLP"
        const val PAIS = "CL"
        const val IDIOMA = "es"
        const val FORMATO_FECHA = "dd/MM/yyyy"
        const val FORMATO_FECHA_HORA = "dd/MM/yyyy HH:mm"
    }

    // Mensajes generales
    object Mensajes {
        const val ERROR_GENERICO = "Ha ocurrido un error. Inténtalo nuevamente."
        const val OPERACION_EXITOSA = "Operación realizada correctamente."
        const val CAMPOS_OBLIGATORIOS = "Completa todos los campos obligatorios."
        const val SIN_RESULTADOS = "No se encontraron resultados."
        const val SIN_CONEXION = "No fue posible completar la operación."
    }
}
