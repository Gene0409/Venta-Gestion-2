
package com.example.ventagestion2.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ventagestion2.data.local.entity.UsuarioEntity

@Composable
fun EditarUsuarioScreen(
    usuario: UsuarioEntity,
    onGuardar: (UsuarioEntity) -> Unit,
    onVolver: () -> Unit
) {
    var nombres by remember(usuario.id) { mutableStateOf(usuario.nombres) }
    var apellidos by remember(usuario.id) { mutableStateOf(usuario.apellidos) }
    var nombreUsuario by remember(usuario.id) { mutableStateOf(usuario.nombreUsuario) }
    var correo by remember(usuario.id) { mutableStateOf(usuario.correo) }
    var telefono by remember(usuario.id) { mutableStateOf(usuario.telefono) }
    var rol by remember(usuario.id) { mutableStateOf(usuario.rol) }
    var error by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Editar usuario", style = MaterialTheme.typography.headlineMedium)
        Text("Identificador: ${usuario.id}")

        OutlinedTextField(
            value = nombres,
            onValueChange = { nombres = it; error = null },
            label = { Text("Nombres") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = apellidos,
            onValueChange = { apellidos = it; error = null },
            label = { Text("Apellidos") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = nombreUsuario,
            onValueChange = { nombreUsuario = it; error = null },
            label = { Text("Nombre de usuario") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = correo,
            onValueChange = { correo = it; error = null },
            label = { Text("Correo electrónico") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = telefono,
            onValueChange = { telefono = it },
            label = { Text("Teléfono") },
            modifier = Modifier.fillMaxWidth()
        )

        Text("Rol", style = MaterialTheme.typography.titleMedium)

        listOf("ADMINISTRADOR", "SUPERVISOR", "VENDEDOR", "AUDITOR").forEach { opcion ->
            Row {
                RadioButton(
                    selected = rol.equals(opcion, ignoreCase = true),
                    onClick = { rol = opcion }
                )
                Text(
                    when (opcion) {
                        "ADMINISTRADOR" -> "Administrador"
                        "SUPERVISOR" -> "Supervisor"
                        "AUDITOR" -> "Auditor"
                        else -> "Vendedor"
                    },
                    modifier = Modifier.padding(top = 12.dp)
                )
            }
        }

        error?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
        }

        Button(
            onClick = {
                when {
                    nombres.isBlank() -> error = "Ingresa los nombres."
                    apellidos.isBlank() -> error = "Ingresa los apellidos."
                    nombreUsuario.isBlank() -> error = "Ingresa el usuario."
                    !correo.contains("@") -> error = "Ingresa un correo válido."
                    else -> onGuardar(
                        usuario.copy(
                            nombres = nombres.trim(),
                            apellidos = apellidos.trim(),
                            nombreUsuario = nombreUsuario.trim(),
                            correo = correo.trim(),
                            telefono = telefono.trim(),
                            rol = rol,
                            fechaActualizacion = System.currentTimeMillis()
                        )
                    )
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Guardar cambios")
        }

        OutlinedButton(
            onClick = onVolver,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Cancelar")
        }
    }
}
