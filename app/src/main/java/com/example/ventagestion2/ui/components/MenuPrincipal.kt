package com.example.ventagestion2.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ventagestion2.data.local.entity.UsuarioEntity
import com.example.ventagestion2.ui.navigation.NavRoutes
import com.example.ventagestion2.ui.theme.BackgroundLight
import com.example.ventagestion2.ui.theme.Navy900
import com.example.ventagestion2.ui.theme.TextSecondary

private data class MenuOpcion(
    val titulo: String,
    val descripcion: String,
    val ruta: String
)

@Composable
fun MenuPrincipal(
    usuario: UsuarioEntity,
    onNavigate: (String) -> Unit,
    onLogout: () -> Unit
) {
    val rol = usuario.rol
        .trim()
        .uppercase()
        .replace("Á", "A")

    val nombreCompleto = "${usuario.nombres} ${usuario.apellidos}"

    val opciones = when (rol) {

        "ADMINISTRADOR", "ADMIN" -> listOf(
            MenuOpcion(
                "Panel principal",
                "Indicadores generales del sistema",
                NavRoutes.DASHBOARD
            ),
            MenuOpcion(
                "Catálogo de convenios",
                "Consultar convenios, categorías y comisiones",
                NavRoutes.CATALOGO_CONVENIOS
            ),
            MenuOpcion(
                "Gestión de ventas",
                "Consultar las ventas del sistema",
                NavRoutes.VENTAS
            ),
            MenuOpcion(
                "Gestión de usuarios",
                "Administrar vendedores y supervisores",
                NavRoutes.USUARIOS
            ),
            MenuOpcion(
                "Asignación de vendedores",
                "Asignar vendedores a sus supervisores",
                NavRoutes.ASIGNACIONES
            ),
            MenuOpcion(
                "Historial",
                "Consultar los movimientos del sistema",
                NavRoutes.HISTORIAL
            ),
            MenuOpcion(
                "Reportes",
                "Consultar estadísticas e informes",
                NavRoutes.REPORTES
            ),
            MenuOpcion(
                "Mi perfil",
                "Consultar información de la cuenta",
                NavRoutes.PERFIL
            )
        )

        "SUPERVISOR", "ENCARGADO" -> listOf(
            MenuOpcion(
                "Panel principal",
                "Resumen de las ventas asignadas",
                NavRoutes.DASHBOARD
            ),
            MenuOpcion(
                "Catálogo de convenios",
                "Consultar convenios, categorías y comisiones",
                NavRoutes.CATALOGO_CONVENIOS
            ),
            MenuOpcion(
                "Revisión de ventas",
                "Aprobar, observar o rechazar ventas asignadas",
                NavRoutes.REVISION_VENTAS
            ),
            MenuOpcion(
                "Ventas del equipo",
                "Consultar las ventas de tus vendedores",
                NavRoutes.VENTAS
            ),
            MenuOpcion(
                "Historial",
                "Consultar el historial de revisiones",
                NavRoutes.HISTORIAL
            ),
            MenuOpcion(
                "Reportes",
                "Consultar resultados del equipo",
                NavRoutes.REPORTES
            ),
            MenuOpcion(
                "Mi perfil",
                "Consultar información de la cuenta",
                NavRoutes.PERFIL
            )
        )

        "AUDITOR" -> listOf(
            MenuOpcion(
                "Historial de movimientos",
                "Consultar trazabilidad de las operaciones",
                NavRoutes.HISTORIAL
            ),
            MenuOpcion(
                "Catálogo de convenios",
                "Consultar convenios y categorías",
                NavRoutes.CATALOGO_CONVENIOS
            ),
            MenuOpcion(
                "Mi perfil",
                "Consultar información de la cuenta",
                NavRoutes.PERFIL
            )
        )

        "VENDEDOR" -> listOf(
            MenuOpcion(
                "Panel principal",
                "Consultar el resumen de mis ventas",
                NavRoutes.DASHBOARD
            ),
            MenuOpcion(
                "Catálogo de convenios",
                "Consultar convenios disponibles",
                NavRoutes.CATALOGO_CONVENIOS
            ),
            MenuOpcion(
                "Mis ventas",
                "Consultar mis ventas registradas",
                NavRoutes.VENTAS
            ),
            MenuOpcion(
                "Registrar venta",
                "Ingresar una nueva venta",
                NavRoutes.REGISTRAR_VENTA
            ),
            MenuOpcion(
                "Mi historial",
                "Consultar mis movimientos",
                NavRoutes.HISTORIAL
            ),
            MenuOpcion(
                "Mi perfil",
                "Consultar información de la cuenta",
                NavRoutes.PERFIL
            )
        )

        else -> emptyList()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundLight)
            .padding(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = Navy900
            )
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                Text(
                    text = "VENTA GESTIÓN",
                    color = MaterialTheme.colorScheme.onPrimary,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(12.dp))

                Text(
                    text = nombreCompleto,
                    color = MaterialTheme.colorScheme.onPrimary,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Usuario: ${usuario.nombreUsuario}",
                    color = MaterialTheme.colorScheme.onPrimary
                )

                Text(
                    text = "Rol: ${usuario.rol}",
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        Text(
            text = "Menú principal",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = Navy900
        )

        Spacer(Modifier.height(12.dp))

        if (opciones.isEmpty()) {
            Text(
                text = "No se encontró un menú para este rol.",
                color = MaterialTheme.colorScheme.error
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(
                    items = opciones,
                    key = { it.ruta }
                ) { opcion ->

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        elevation = CardDefaults.cardElevation(
                            defaultElevation = 3.dp
                        ),
                        onClick = {
                            onNavigate(opcion.ruta)
                        }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = opcion.titulo,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Navy900
                                )

                                Spacer(Modifier.height(4.dp))

                                Text(
                                    text = opcion.descripcion,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                            }

                            Text(
                                text = "›",
                                style = MaterialTheme.typography.headlineMedium,
                                color = Navy900
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        Button(
            onClick = onLogout,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Cerrar sesión")
        }
    }
}