
package com.example.ventagestion2.domain.model

enum class RolUsuario {
    ADMINISTRADOR,
    SUPERVISOR,
    VENDEDOR,
    AUDITOR;

    companion object {

        fun desdeTexto(valor: String): RolUsuario? {
            val normalizado = valor.trim()
                .uppercase()
                .replace("Á", "A")

            return when (normalizado) {
                "ADMINISTRADOR", "ADMIN" ->
                    ADMINISTRADOR

                "SUPERVISOR", "ENCARGADO" ->
                    SUPERVISOR

                "VENDEDOR" ->
                    VENDEDOR

                "AUDITOR" ->
                    AUDITOR

                else -> null
            }
        }
    }
}
