package com.example.ventagestion2.ui.navigation

object NavRoutes {

    const val LOGIN = "login"
    const val MENU = "menu"
    const val DASHBOARD = "dashboard"

    const val CATALOGO_CONVENIOS = "catalogo_convenios"

    const val VENTAS = "ventas"
    const val REGISTRAR_VENTA = "registrar_venta"
    const val DETALLE_VENTA = "detalle_venta/{ventaId}"
    const val EDITAR_VENTA = "editar_venta/{ventaId}"
    const val REVISION_VENTAS = "revision_ventas"

    const val USUARIOS = "usuarios"
    const val REGISTRAR_USUARIO = "registrar_usuario"
    const val EDITAR_USUARIO = "editar_usuario/{usuarioId}"
    const val CAMBIAR_PASSWORD = "cambiar_password"

    const val ASIGNACIONES = "asignaciones"
    const val HISTORIAL = "historial"
    const val REPORTES = "reportes"
    const val PERFIL = "perfil"

    fun detalleVenta(ventaId: Long): String {
        return "detalle_venta/$ventaId"
    }

    fun editarVenta(ventaId: Long): String {
        return "editar_venta/$ventaId"
    }

    fun editarUsuario(usuarioId: Long): String {
        return "editar_usuario/$usuarioId"
    }
}