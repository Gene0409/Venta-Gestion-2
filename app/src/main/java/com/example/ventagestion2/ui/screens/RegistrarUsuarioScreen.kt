
package com.example.ventagestion2.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp

@Composable
fun RegistrarUsuarioScreen(
    onGuardar: (
        String, String, String, String, String, String, String
    ) -> Unit,
    onVolver: () -> Unit
) {
    var nombres by remember { mutableStateOf("") }
    var apellidos by remember { mutableStateOf("") }
    var nombreUsuario by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var rol by remember { mutableStateOf("VENDEDOR") }
    var error by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            "Registrar usuario",
            style = MaterialTheme.typography.headlineMedium
        )

        OutlinedTextField(
            value = nombres,
            onValueChange = { nombres = it; error = null },
            label = { Text("Nombres *") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        OutlinedTextField(
            value = apellidos,
            onValueChange = { apellidos = it; error = null },
            label = { Text("Apellidos *") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        OutlinedTextField(
            value = correo,
            onValueChange = { correo = it; error = null },
            label = { Text("Correo electrónico *") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        OutlinedTextField(
            value = telefono,
            onValueChange = { telefono = it },
            label = { Text("Teléfono") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        HorizontalDivider()

        Text("Datos de acceso", style = MaterialTheme.typography.titleMedium)

        OutlinedTextField(
            value = nombreUsuario,
            onValueChange = { nombreUsuario = it; error = null },
            label = { Text("Nombre de usuario *") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        OutlinedTextField(
            value = password,
            onValueChange = { password = it; error = null },
            label = { Text("Contraseña *") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        HorizontalDivider()

        Text("Selecciona el rol", style = MaterialTheme.typography.titleMedium)

        listOf(
            "ADMINISTRADOR",
            "SUPERVISOR",
            "VENDEDOR",
            "AUDITOR"
        ).forEach { opcion ->
            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                RadioButton(
                    selected = rol == opcion,
                    onClick = { rol = opcion }
                )
                Text(
                    when (opcion) {
                        "ADMINISTRADOR" -> "Administrador"
                        "SUPERVISOR" -> "Supervisor"
                        "AUDITOR" -> "Auditor"
                        else -> "Vendedor"
                    }
                )
            }
        }

        error?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
        }

        Button(
            onClick = {
                when {
                    nombres.isBlank() ->
                        error = "Ingresa los nombres."

                    apellidos.isBlank() ->
                        error = "Ingresa los apellidos."

                    !correo.contains("@") ->
                        error = "Ingresa un correo válido."

                    nombreUsuario.isBlank() ->
                        error = "Ingresa el nombre de usuario."

                    password.length < 8 ->
                        error = "La contraseña debe tener al menos 8 caracteres."

                    else -> {
                        onGuardar(
                            nombres.trim(),
                            apellidos.trim(),
                            nombreUsuario.trim(),
                            correo.trim(),
                            password,
                            rol,
                            telefono.trim()
                        )
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Guardar usuario")
        }

        OutlinedButton(
            onClick = onVolver,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Cancelar")
        }

        Text(
            "* Campos obligatorios",
            style = MaterialTheme.typography.bodySmall
        )
    }
}
