
package com.example.ventagestion2.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ventagestion2.data.local.entity.UsuarioEntity

@Composable
fun PerfilScreen(
    usuario: UsuarioEntity,
    onCambiarPassword: () -> Unit,
    onCerrarSesion: () -> Unit,
    onVolver: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "Mi perfil",
            style = MaterialTheme.typography.headlineMedium
        )

        ElevatedCard(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    "${usuario.nombres} ${usuario.apellidos}",
                    style = MaterialTheme.typography.titleLarge
                )

                HorizontalDivider()

                Text("Nombre de usuario")
                Text(usuario.nombreUsuario)

                Text("Correo electrónico")
                Text(usuario.correo)

                Text("Teléfono")
                Text(usuario.telefono.ifBlank { "No registrado" })

                Text("Rol")
                Text(usuario.rol)

                Text("Estado")
                Text(
                    if (usuario.activo) "Activo" else "Desactivado",
                    color = if (usuario.activo) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.error
                    }
                )
            }
        }

        Button(
            onClick = onCambiarPassword,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Cambiar contraseña")
        }

        OutlinedButton(
            onClick = onCerrarSesion,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Cerrar sesión")
        }

        TextButton(
            onClick = onVolver,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Volver")
        }
    }
}
