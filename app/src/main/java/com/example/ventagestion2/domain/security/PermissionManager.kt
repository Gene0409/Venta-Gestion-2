
package com.example.ventagestion2.domain.security

import com.example.ventagestion2.domain.model.Permiso
import com.example.ventagestion2.domain.model.RolUsuario

object PermissionManager {

    fun permisosDe(rol: RolUsuario): Set<Permiso> {
        return when (rol) {

            RolUsuario.VENDEDOR -> setOf(
                Permiso.REGISTRAR_VENTA,
                Permiso.VER_VENTAS_PROPIAS,
                Permiso.EDITAR_VENTA_PROPIA,
                Permiso.ENVIAR_VENTA_REVISION,
                Permiso.VER_HISTORIAL
            )

            RolUsuario.SUPERVISOR -> setOf(
                Permiso.VER_VENTAS_ASIGNADAS,
                Permiso.APROBAR_VENTA,
                Permiso.OBSERVAR_VENTA,
                Permiso.RECHAZAR_VENTA,
                Permiso.VER_HISTORIAL,
                Permiso.VER_REPORTES
            )

            RolUsuario.AUDITOR -> setOf(
                Permiso.VER_HISTORIAL
            )

            RolUsuario.ADMINISTRADOR -> setOf(
                Permiso.VER_TODAS_LAS_VENTAS,
                Permiso.ADMINISTRAR_VENTAS,
                Permiso.ADMINISTRAR_USUARIOS,
                Permiso.ASIGNAR_SUPERVISORES,
                Permiso.VER_REPORTES,
                Permiso.VER_HISTORIAL
            )
        }
    }

    fun tienePermiso(
        rol: RolUsuario,
        permiso: Permiso
    ): Boolean {
        return permiso in permisosDe(rol)
    }

    fun puedeVerVenta(
        rol: RolUsuario,
        usuarioId: Long,
        vendedorId: Long,
        supervisorAsignadoId: Long?
    ): Boolean {
        return when (rol) {

            RolUsuario.ADMINISTRADOR -> true

            RolUsuario.VENDEDOR ->
                usuarioId == vendedorId

            RolUsuario.SUPERVISOR ->
                supervisorAsignadoId == usuarioId

            RolUsuario.AUDITOR -> false
        }
    }

    fun puedeRevisarVenta(
        rol: RolUsuario,
        supervisorId: Long,
        vendedorId: Long,
        supervisorAsignadoId: Long?
    ): Boolean {
        return rol == RolUsuario.SUPERVISOR &&
                supervisorId != vendedorId &&
                supervisorAsignadoId == supervisorId
    }

    fun puedeAdministrarUsuarios(
        rol: RolUsuario
    ): Boolean {
        return rol == RolUsuario.ADMINISTRADOR
    }

    fun puedeAsignarSupervisores(
        rol: RolUsuario
    ): Boolean {
        return rol == RolUsuario.ADMINISTRADOR
    }

    fun puedeAdministrarVentas(
        rol: RolUsuario
    ): Boolean {
        return rol == RolUsuario.ADMINISTRADOR
    }

    fun puedeConsultarReportes(
        rol: RolUsuario
    ): Boolean {
        return rol == RolUsuario.ADMINISTRADOR ||
                rol == RolUsuario.SUPERVISOR
    }
}
