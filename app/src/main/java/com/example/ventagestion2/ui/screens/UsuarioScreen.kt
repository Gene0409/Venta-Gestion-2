
package com.example.ventagestion2.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ventagestion2.data.local.entity.UsuarioEntity
import com.example.ventagestion2.ui.components.UsuarioAdministracionCard

@Composable
fun UsuariosScreen(
    usuarios: List<UsuarioEntity>,
    onRegistrar: () -> Unit,
    onEditar: (UsuarioEntity) -> Unit,
    onCambiarEstado: (UsuarioEntity) -> Unit,
    onVolver: () -> Unit
) {
    var busqueda by remember { mutableStateOf("") }
    var filtroRol by remember { mutableStateOf("TODOS") }

    val filtrados = usuarios.filter { usuario ->
        val coincideTexto =
            busqueda.isBlank() ||
                    usuario.nombres.contains(busqueda, true) ||
                    usuario.apellidos.contains(busqueda, true) ||
                    usuario.nombreUsuario.contains(busqueda, true) ||
                    usuario.correo.contains(busqueda, true)

        val coincideRol = filtroRol == "TODOS" ||
                usuario.rol.trim().equals(filtroRol, true)

        coincideTexto && coincideRol
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            "Gestión de usuarios",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(Modifier.height(8.dp))
        Text("Usuarios registrados: ${usuarios.size}")

        Spacer(Modifier.height(12.dp))

        Button(
            onClick = onRegistrar,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Registrar usuario")
        }

        Spacer(Modifier.height(10.dp))

        OutlinedTextField(
            value = busqueda,
            onValueChange = { busqueda = it },
            label = { Text("Buscar por nombre, usuario o correo") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(Modifier.height(10.dp))

        Text("Filtrar por rol")

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            listOf("TODOS", "ADMINISTRADOR", "SUPERVISOR", "VENDEDOR", "AUDITOR")
                .forEach { rol ->
                    FilterChip(
                        selected = filtroRol == rol,
                        onClick = { filtroRol = rol },
                        label = {
                            Text(
                                when (rol) {
                                    "TODOS" -> "Todos"
                                    "ADMINISTRADOR" -> "Admin"
                                    else -> rol.lowercase()
                                        .replaceFirstChar { it.uppercase() }
                                }
                            )
                        }
                    )
                }
        }

        Spacer(Modifier.height(12.dp))

        if (filtrados.isEmpty()) {
            Text("No se encontraron usuarios.")
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtrados, key = { it.id }) { usuario ->
                    UsuarioAdministracionCard(
                        usuario = usuario,
                        onEditar = onEditar,
                        onCambiarEstado = onCambiarEstado
                    )
                }
            }
        }

        OutlinedButton(
            onClick = onVolver,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Volver")
        }
    }
}
