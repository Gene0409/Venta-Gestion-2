
package com.example.ventagestion2.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp

@Composable
fun CambiarPasswordScreen(
    onGuardar: (String) -> Unit,
    onVolver: () -> Unit
) {
    var nuevaPassword by remember { mutableStateOf("") }
    var confirmarPassword by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "Cambiar contraseña",
            style = MaterialTheme.typography.headlineMedium
        )

        Text("La nueva contraseña debe tener al menos 8 caracteres.")

        OutlinedTextField(
            value = nuevaPassword,
            onValueChange = {
                nuevaPassword = it
                error = null
            },
            label = { Text("Nueva contraseña") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        OutlinedTextField(
            value = confirmarPassword,
            onValueChange = {
                confirmarPassword = it
                error = null
            },
            label = { Text("Confirmar contraseña") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        error?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
        }

        Button(
            onClick = {
                when {
                    nuevaPassword.length < 8 ->
                        error = "La contraseña debe tener al menos 8 caracteres."

                    nuevaPassword != confirmarPassword ->
                        error = "Las contraseñas no coinciden."

                    else -> onGuardar(nuevaPassword)
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Actualizar contraseña")
        }

        OutlinedButton(
            onClick = onVolver,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Cancelar")
        }
    }
}
