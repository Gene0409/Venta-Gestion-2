package com.example.ventagestion2.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RolUsuarioTest {

    @Test
    fun reconoceLosCuatroRoles() {
        assertEquals(RolUsuario.ADMINISTRADOR, RolUsuario.desdeTexto("ADMINISTRADOR"))
        assertEquals(RolUsuario.SUPERVISOR, RolUsuario.desdeTexto("SUPERVISOR"))
        assertEquals(RolUsuario.VENDEDOR, RolUsuario.desdeTexto("VENDEDOR"))
        assertEquals(RolUsuario.AUDITOR, RolUsuario.desdeTexto("AUDITOR"))
    }

    @Test
    fun normalizaAliasYEspacios() {
        assertEquals(RolUsuario.ADMINISTRADOR, RolUsuario.desdeTexto(" admin "))
        assertEquals(RolUsuario.SUPERVISOR, RolUsuario.desdeTexto("encargado"))
    }

    @Test
    fun rechazaRolesDesconocidos() {
        assertNull(RolUsuario.desdeTexto("INVITADO"))
    }
}
