
package com.example.ventagestion2.ui.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ventagestion2.data.remote.RetrofitClient
import com.example.ventagestion2.data.repository.ConvenioRepositoryImpl
import com.example.ventagestion2.data.local.entity.UsuarioEntity
import com.example.ventagestion2.data.local.entity.VentaEntity
import com.example.ventagestion2.ui.components.MenuPrincipal
import com.example.ventagestion2.ui.screens.*
import com.example.ventagestion2.viewmodel.*

@Composable
fun AppNavigation(
    usuarioViewModel: UsuarioViewModel = viewModel(),
    ventaViewModel: VentaViewModel = viewModel(),
    historialViewModel: HistorialViewModel = viewModel()
) {
    val navController = rememberNavController()
    val indicadorUfViewModel: IndicadorUfViewModel = viewModel()
    val estadoUf by indicadorUfViewModel.estado.collectAsState()

    // ViewModel del catálogo de convenios
    val convenioViewModel: ConvenioViewModel = viewModel(
        factory = remember {
            object : ViewModelProvider.Factory {

                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(
                    modelClass: Class<T>
                ): T {
                    if (
                        modelClass.isAssignableFrom(
                            ConvenioViewModel::class.java
                        )
                    ) {
                        return ConvenioViewModel(
                            ConvenioRepositoryImpl(
                                RetrofitClient.convenioApi
                            )
                        ) as T
                    }

                    throw IllegalArgumentException(
                        "ViewModel no reconocido: ${modelClass.name}"
                    )
                }
            }
        }
    )

    // Estados de usuario
    val usuario by usuarioViewModel.usuarioAutenticado.collectAsState()
    val errorLogin by usuarioViewModel.errorLogin.collectAsState()
    val loginCargando by usuarioViewModel.loginCargando.collectAsState()
    val usuarios by usuarioViewModel.usuarios.collectAsState()

    val requierePrimerAdministrador by
    usuarioViewModel.requierePrimerAdministrador.collectAsState()

    val creacionInicialCargando by
    usuarioViewModel.creacionInicialCargando.collectAsState()

    val mensajeUsuario by usuarioViewModel.mensaje.collectAsState()

    // Estados de ventas
    val ventas by ventaViewModel.ventas.collectAsState()
    val ventasVendedor by ventaViewModel.ventasVendedor.collectAsState()
    val ventasSupervisor by ventaViewModel.ventasSupervisor.collectAsState()
    val pendientes by ventaViewModel.ventasPendientes.collectAsState()
    val aprobadas by ventaViewModel.ventasAprobadas.collectAsState()
    val observadas by ventaViewModel.ventasObservadas.collectAsState()
    val monto by ventaViewModel.montoTotal.collectAsState()

    val pendientesSupervisor by
    ventaViewModel.ventasPendientesSupervisor.collectAsState()

    // Estado del historial
    val historial by historialViewModel.historial.collectAsState()

    // Elementos seleccionados
    var ventaSeleccionada by remember {
        mutableStateOf<VentaEntity?>(null)
    }

    var usuarioSeleccionado by remember {
        mutableStateOf<UsuarioEntity?>(null)
    }

    // Identificación de roles
    val rol = usuario?.rol?.trim()?.uppercase()

    val esAdministrador =
        rol == "ADMINISTRADOR" || rol == "ADMIN"

    val esSupervisor =
        rol == "SUPERVISOR" || rol == "ENCARGADO"

    val esAuditor = rol == "AUDITOR"

    // Cargar información según el usuario autenticado
    LaunchedEffect(usuario?.id) {
        usuario?.let { sesion ->
            indicadorUfViewModel.cargar()
            when {
                esAdministrador -> ventaViewModel.cargarVentasAdministrador(sesion.id)
                esSupervisor -> {
                    ventaViewModel.cargarVentasSupervisor(sesion.id)
                    ventaViewModel.cargarPendientesSupervisor(sesion.id)
                }
                esAuditor -> Unit
                else -> ventaViewModel.cargarVentasVendedor(sesion.id)
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = NavRoutes.LOGIN
    ) {

        // -----------------------------------------
        // INICIO DE SESIÓN
        // -----------------------------------------

        composable(NavRoutes.LOGIN) {

            LoginScreen(
                onIniciarSesion = { nombre, password ->
                    usuarioViewModel.iniciarSesion(
                        nombre,
                        password
                    )
                },
                error = errorLogin,
                cargando = loginCargando,
                requierePrimerAdministrador =
                    requierePrimerAdministrador != false,
                creacionInicialCargando = creacionInicialCargando,
                mensaje = mensajeUsuario,
                onCrearPrimerAdministrador = {
                        nombres,
                        apellidos,
                        nombreUsuario,
                        correo,
                        password,
                        telefono ->

                    usuarioViewModel.crearPrimerAdministrador(
                        nombres = nombres,
                        apellidos = apellidos,
                        nombreUsuario = nombreUsuario,
                        correo = correo,
                        password = password,
                        telefono = telefono
                    )
                }
            )

            LaunchedEffect(usuario?.id) {
                if (usuario != null) {
                    navController.navigate(NavRoutes.MENU) {
                        popUpTo(NavRoutes.LOGIN) {
                            inclusive = true
                        }
                    }
                }
            }
        }

        // -----------------------------------------
        // MENÚ PRINCIPAL
        // -----------------------------------------

        composable(NavRoutes.MENU) {

            usuario?.let { sesion ->

                MenuPrincipal(
                    usuario = sesion,
                    onNavigate = { ruta ->
                        navController.navigate(ruta)
                    },
                    onLogout = {
                        usuarioViewModel.cerrarSesion()

                        navController.navigate(NavRoutes.LOGIN) {
                            popUpTo(NavRoutes.MENU) {
                                inclusive = true
                            }
                        }
                    }
                )
            }
        }

        // -----------------------------------------
        // CATÁLOGO DE CONVENIOS
        // -----------------------------------------

        composable(NavRoutes.CATALOGO_CONVENIOS) {

            if (usuario != null) {
                CatalogoConveniosScreen(
                    viewModel = convenioViewModel,
                    onVolver = {
                        navController.popBackStack()
                    }
                )
            } else {
                PantallaAccesoDenegado {
                    navController.popBackStack()
                }
            }
        }

        // -----------------------------------------
        // DASHBOARD
        // -----------------------------------------

        composable(NavRoutes.DASHBOARD) {

            DashboardScreen(
                cantidadVentas = when {
                    esAdministrador -> ventas.size
                    esSupervisor -> ventasSupervisor.size
                    else -> ventasVendedor.size
                },
                pendientes = if (esSupervisor) {
                    pendientesSupervisor.size
                } else {
                    pendientes.size
                },
                aprobadas = aprobadas.size,
                observadas = observadas.size,
                montoTotal = monto,
                onVolver = {
                    navController.popBackStack()
                }
            )
        }

        // -----------------------------------------
        // GESTIÓN DE USUARIOS
        // -----------------------------------------

        composable(NavRoutes.USUARIOS) {

            if (esAdministrador) {

                UsuariosScreen(
                    usuarios = usuarios,
                    onRegistrar = {
                        navController.navigate(
                            NavRoutes.REGISTRAR_USUARIO
                        )
                    },
                    onEditar = {
                        usuarioSeleccionado = it

                        navController.navigate(
                            NavRoutes.editarUsuario(it.id)
                        )
                    },
                    onCambiarEstado = {
                        if (it.activo) {
                            usuarioViewModel.desactivarUsuario(it.id)
                        } else {
                            usuarioViewModel.activarUsuario(it.id)
                        }
                    },
                    onVolver = {
                        navController.popBackStack()
                    }
                )

            } else {
                PantallaAccesoDenegado {
                    navController.popBackStack()
                }
            }
        }

        // -----------------------------------------
        // REGISTRAR USUARIO
        // -----------------------------------------

        composable(NavRoutes.REGISTRAR_USUARIO) {

            if (esAdministrador) {

                RegistrarUsuarioScreen(
                    onGuardar = {
                            nombres,
                            apellidos,
                            nombreUsuario,
                            correo,
                            password,
                            rolUsuario,
                            telefono ->

                        usuarioViewModel.registrarUsuario(
                            UsuarioEntity(
                                nombres = nombres,
                                apellidos = apellidos,
                                nombreUsuario = nombreUsuario,
                                correo = correo,
                                passwordHash = "",
                                rol = rolUsuario,
                                telefono = telefono
                            ),
                            password
                        )
                        navController.popBackStack()
                    },
                    onVolver = {
                        navController.popBackStack()
                    }
                )

            } else {
                PantallaAccesoDenegado {
                    navController.popBackStack()
                }
            }
        }

        // -----------------------------------------
        // EDITAR USUARIO
        // -----------------------------------------

        composable(
            NavRoutes.EDITAR_USUARIO,
            arguments = listOf(
                navArgument("usuarioId") {
                    type = NavType.LongType
                }
            )
        ) { entrada ->

            val id = entrada.arguments?.getLong("usuarioId")

            val seleccionado =
                usuarios.firstOrNull { it.id == id }
                    ?: usuarioSeleccionado

            if (esAdministrador && seleccionado != null) {

                EditarUsuarioScreen(
                    usuario = seleccionado,
                    onGuardar = {
                        usuarioViewModel.actualizarUsuario(it)
                        navController.popBackStack()
                    },
                    onVolver = {
                        navController.popBackStack()
                    }
                )

            } else {
                PantallaAccesoDenegado {
                    navController.popBackStack()
                }
            }
        }

        // -----------------------------------------
        // CAMBIAR CONTRASEÑA
        // -----------------------------------------

        composable(NavRoutes.CAMBIAR_PASSWORD) {

            val sesion = usuario

            if (sesion != null) {

                CambiarPasswordScreen(
                    onGuardar = { password ->

                        usuarioViewModel.cambiarPassword(
                            sesion.id,
                            password
                        )

                        navController.popBackStack()
                    },
                    onVolver = {
                        navController.popBackStack()
                    }
                )

            } else {
                PantallaAccesoDenegado {
                    navController.popBackStack()
                }
            }
        }

        // -----------------------------------------
        // LISTADO DE VENTAS
        // -----------------------------------------

        composable(NavRoutes.VENTAS) {

            if (usuario != null) {

                VentasScreen(
                    ventas = ventasVendedor,
                    onRegistrar = {
                        navController.navigate(
                            NavRoutes.REGISTRAR_VENTA
                        )
                    },
                    onSeleccionar = {
                        ventaSeleccionada = it

                        navController.navigate(
                            NavRoutes.detalleVenta(it.id)
                        )
                    },
                    onVolver = {
                        navController.popBackStack()
                    }
                )

            } else {
                PantallaAccesoDenegado {
                    navController.popBackStack()
                }
            }
        }

        // -----------------------------------------
        // REGISTRAR VENTA CON CONVENIO
        // -----------------------------------------

        composable(NavRoutes.REGISTRAR_VENTA) {

            val sesion = usuario

            if (sesion != null) {

                RegistrarVentaScreen(
                    viewModel = convenioViewModel,

                    onGuardar = {
                            cliente,
                            contacto,
                            descripcion,
                            cantidad,
                            precio,
                            observacion,
                            convenioId,
                            convenioNombre,
                            codigoAutorizacion,
                            comprobanteUri ->

                        ventaViewModel.registrarVenta(
                            VentaEntity(
                                vendedorId = sesion.id,
                                supervisorId = sesion.supervisorId,

                                clienteNombre = cliente,
                                clienteContacto = contacto,
                                descripcion = descripcion,

                                convenioId = convenioId,
                                convenioNombre = convenioNombre,
                                codigoAutorizacion = codigoAutorizacion,
                                comprobanteUri = comprobanteUri,

                                cantidad = cantidad,
                                precioUnitario = precio,
                                montoTotal = cantidad.toLong() * precio,

                                estado = "BORRADOR",

                                observacionVendedor =
                                    observacion.ifBlank { null }
                            )
                        )

                        navController.popBackStack()
                    },

                    onVolver = {
                        navController.popBackStack()
                    }
                )

            } else {
                PantallaAccesoDenegado {
                    navController.popBackStack()
                }
            }
        }

        // -----------------------------------------
        // DETALLE DE VENTA
        // -----------------------------------------

        composable(
            NavRoutes.DETALLE_VENTA,
            arguments = listOf(
                navArgument("ventaId") {
                    type = NavType.LongType
                }
            )
        ) { entrada ->

            val id = entrada.arguments?.getLong("ventaId")

            val venta =
                ventaSeleccionada?.takeIf { it.id == id }

            val sesion = usuario

            if (
                venta != null &&
                sesion != null &&
                venta.vendedorId == sesion.id
            ) {

                DetalleVentaScreen(
                    venta = venta,
                    onVolver = {
                        navController.popBackStack()
                    },
                    onEditar = {
                        navController.navigate(
                            NavRoutes.editarVenta(venta.id)
                        )
                    },
                    onEnviarRevision = {
                        ventaViewModel.enviarVenta(
                            venta.id,
                            sesion.id
                        )
                        navController.popBackStack()
                    },
                    onEliminar = {
                        if (venta.estado == "BORRADOR") {
                            ventaViewModel.eliminarBorrador(
                                ventaId = venta.id,
                                vendedorId = sesion.id
                            ) { eliminado ->
                                if (eliminado) {
                                    ventaSeleccionada = null
                                    navController.popBackStack()
                                }
                            }
                        }
                    }
                )

            } else {
                PantallaAccesoDenegado {
                    navController.popBackStack()
                }
            }
        }

        // -----------------------------------------
        // EDITAR VENTA
        // -----------------------------------------

        composable(
            NavRoutes.EDITAR_VENTA,
            arguments = listOf(
                navArgument("ventaId") {
                    type = NavType.LongType
                }
            )
        ) { entrada ->

            val id = entrada.arguments?.getLong("ventaId")

            val venta =
                ventaSeleccionada?.takeIf { it.id == id }

            val sesion = usuario

            if (
                venta != null &&
                sesion != null &&
                venta.vendedorId == sesion.id &&
                (
                        venta.estado == "BORRADOR" ||
                                venta.estado == "OBSERVADA"
                        )
            ) {

                EditarVentaScreen(
                    venta = venta,
                    onGuardar = {
                        ventaViewModel.actualizarVenta(it)
                        ventaSeleccionada = it
                        navController.popBackStack()
                    },
                    onVolver = {
                        navController.popBackStack()
                    }
                )

            } else {
                PantallaAccesoDenegado {
                    navController.popBackStack()
                }
            }
        }

        // -----------------------------------------
        // REVISIÓN DE VENTAS
        // -----------------------------------------

        composable(NavRoutes.REVISION_VENTAS) {

            val supervisor = usuario

            if (supervisor != null && esSupervisor) {

                RevisionVentasScreen(
                    ventas = pendientesSupervisor,
                    onVolver = {
                        navController.popBackStack()
                    },
                    onAprobar = {
                        ventaViewModel.aprobarVenta(
                            it.id,
                            supervisor.id
                        )
                    },
                    onObservar = { venta, observacion ->
                        ventaViewModel.observarVenta(
                            venta.id,
                            supervisor.id,
                            observacion
                        )
                    },
                    onRechazar = { venta, motivo ->
                        ventaViewModel.rechazarVenta(
                            venta.id,
                            supervisor.id,
                            motivo
                        )
                    }
                )

            } else {
                PantallaAccesoDenegado {
                    navController.popBackStack()
                }
            }
        }

        // -----------------------------------------
        // ASIGNACIÓN DE SUPERVISORES
        // -----------------------------------------

        composable(NavRoutes.ASIGNACIONES) {

            if (esAdministrador) {

                AsignacionSupervisorScreen(
                    onVolver = {
                        navController.popBackStack()
                    }
                )

            } else {
                PantallaAccesoDenegado {
                    navController.popBackStack()
                }
            }
        }

        // -----------------------------------------
        // HISTORIAL
        // -----------------------------------------

        composable(NavRoutes.HISTORIAL) {

            val sesion = usuario

            if (sesion != null) {

                LaunchedEffect(sesion.id, sesion.rol) {
                    try {
                        // Primero sincroniza las ventas para satisfacer las claves foráneas
                        // del historial local; después descarga la auditoría del servidor.
                        ventaViewModel.sincronizarAhora(sesion.id, sesion.rol)
                        historialViewModel.sincronizar()
                    } catch (_: Exception) {
                        // Se conserva la última información local si no hay conexión.
                    }
                    historialViewModel.mostrarTodo()
                }

                HistorialScreen(
                    registros = historial,
                    onVolver = {
                        navController.popBackStack()
                    }
                )

            } else {
                PantallaAccesoDenegado {
                    navController.popBackStack()
                }
            }
        }

        // -----------------------------------------
        // REPORTES
        // -----------------------------------------

        composable(NavRoutes.REPORTES) {

            val sesion = usuario

            when {
                sesion == null -> {
                    PantallaAccesoDenegado {
                        navController.popBackStack()
                    }
                }

                esAdministrador -> {
                    ReportesScreen(
                        ventas = ventas,
                        onVolver = { navController.popBackStack() },
                        ufPesos = estadoUf.valorPesos,
                        fechaUf = estadoUf.fecha,
                        cargandoUf = estadoUf.cargando,
                        errorUf = estadoUf.error,
                        onActualizarUf = indicadorUfViewModel::cargar
                    )
                }

                esSupervisor -> {
                    ReportesScreen(
                        ventas = ventasSupervisor,
                        onVolver = { navController.popBackStack() },
                        ufPesos = estadoUf.valorPesos,
                        fechaUf = estadoUf.fecha,
                        cargandoUf = estadoUf.cargando,
                        errorUf = estadoUf.error,
                        onActualizarUf = indicadorUfViewModel::cargar
                    )
                }

                else -> {
                    PantallaAccesoDenegado {
                        navController.popBackStack()
                    }
                }
            }
        }

        // -----------------------------------------
        // PERFIL
        // -----------------------------------------

        composable(NavRoutes.PERFIL) {

            val sesion = usuario

            if (sesion != null) {

                PerfilScreen(
                    usuario = sesion,
                    onCambiarPassword = {
                        navController.navigate(
                            NavRoutes.CAMBIAR_PASSWORD
                        )
                    },
                    onCerrarSesion = {
                        usuarioViewModel.cerrarSesion()

                        navController.navigate(NavRoutes.LOGIN) {
                            popUpTo(NavRoutes.MENU) {
                                inclusive = true
                            }
                        }
                    },
                    onVolver = {
                        navController.popBackStack()
                    }
                )

            } else {
                PantallaAccesoDenegado {
                    navController.popBackStack()
                }
            }
        }
    }
}

// -----------------------------------------
// PANTALLA DE ACCESO DENEGADO
// -----------------------------------------

@Composable
private fun PantallaAccesoDenegado(
    onVolver: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Acceso no autorizado",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.error
        )

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = onVolver
        ) {
            Text("Volver")
        }
    }
}
