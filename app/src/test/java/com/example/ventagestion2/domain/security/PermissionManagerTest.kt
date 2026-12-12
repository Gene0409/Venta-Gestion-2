package com.example.ventagestion2.domain.security

import com.example.ventagestion2.domain.model.Permiso
import com.example.ventagestion2.domain.model.RolUsuario
import org.junit.Assert.*
import org.junit.Test

class PermissionManagerTest {

    @Test
    fun auditorSoloTieneAccesoDeConsultaAlHistorial() {
        val permisos = PermissionManager.permisosDe(RolUsuario.AUDITOR)
        assertTrue(Permiso.VER_HISTORIAL in permisos)
        assertFalse(Permiso.REGISTRAR_VENTA in permisos)
        assertFalse(Permiso.APROBAR_VENTA in permisos)
        assertFalse(Permiso.ADMINISTRAR_USUARIOS in permisos)
        assertFalse(Permiso.ADMINISTRAR_VENTAS in permisos)
    }

    @Test
    fun auditorNoPuedeConsultarVentasIndividualesNiAdministrar() {
        assertFalse(
            PermissionManager.puedeVerVenta(
                RolUsuario.AUDITOR,
                usuarioId = 99L,
                vendedorId = 10L,
                supervisorAsignadoId = 20L
            )
        )
        assertFalse(PermissionManager.puedeAdministrarUsuarios(RolUsuario.AUDITOR))
        assertFalse(PermissionManager.puedeAsignarSupervisores(RolUsuario.AUDITOR))
        assertFalse(PermissionManager.puedeAdministrarVentas(RolUsuario.AUDITOR))
    }

    @Test
    fun losRolesOperativosConservanSusPermisosPrincipales() {
        assertTrue(PermissionManager.tienePermiso(
            RolUsuario.VENDEDOR, Permiso.REGISTRAR_VENTA
        ))
        assertTrue(PermissionManager.tienePermiso(
            RolUsuario.SUPERVISOR, Permiso.APROBAR_VENTA
        ))
        assertTrue(PermissionManager.tienePermiso(
            RolUsuario.ADMINISTRADOR, Permiso.ADMINISTRAR_USUARIOS
        ))
    }
}
