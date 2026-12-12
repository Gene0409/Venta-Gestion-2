
package com.example.ventagestion2.utils

import android.util.Patterns

object ValidationUtils {

    fun esNombreValido(nombre: String): Boolean {
        return nombre.trim().length >= 2 &&
                nombre.trim().all {
                    it.isLetter() || it.isWhitespace() ||
                            it == '-' || it == '\''
                }
    }

    fun esCorreoValido(correo: String): Boolean {
        return correo.isNotBlank() &&
                Patterns.EMAIL_ADDRESS.matcher(correo.trim()).matches()
    }

    fun esTelefonoValido(telefono: String): Boolean {
        val limpio = telefono.filter { it.isDigit() || it == '+' }
        return limpio.length in 8..13
    }

    fun esUsuarioValido(usuario: String): Boolean {
        return usuario.matches(Regex("^[a-zA-Z0-9._-]{4,30}$"))
    }

    fun esPasswordValida(password: String): Boolean {
        return password.length >= 8 &&
                password.any { it.isUpperCase() } &&
                password.any { it.isLowerCase() } &&
                password.any { it.isDigit() }
    }

    fun esMontoValido(monto: String): Boolean {
        val valor = CurrencyUtils.convertirANumero(monto)
        return valor != null && valor > 0
    }

    fun esCantidadValida(cantidad: String): Boolean {
        val valor = cantidad.toIntOrNull()
        return valor != null && valor > 0
    }

    fun esDescripcionValida(descripcion: String): Boolean {
        return descripcion.trim().length >= 3
    }

    fun esCampoObligatorioValido(valor: String): Boolean {
        return valor.isNotBlank()
    }

    fun validarCorreo(correo: String): String? {
        return when {
            correo.isBlank() -> "El correo es obligatorio."
            !esCorreoValido(correo) -> "Ingresa un correo válido."
            else -> null
        }
    }

    fun validarPassword(password: String): String? {
        return when {
            password.isBlank() -> "La contraseña es obligatoria."
            password.length < 8 -> "Debe tener al menos 8 caracteres."
            !password.any { it.isUpperCase() } ->
                "Debe incluir una letra mayúscula."
            !password.any { it.isLowerCase() } ->
                "Debe incluir una letra minúscula."
            !password.any { it.isDigit() } ->
                "Debe incluir al menos un número."
            else -> null
        }
    }

    fun validarMonto(monto: String): String? {
        return when {
            monto.isBlank() -> "El monto es obligatorio."
            !esMontoValido(monto) -> "Ingresa un monto mayor que cero."
            else -> null
        }
    }
}
