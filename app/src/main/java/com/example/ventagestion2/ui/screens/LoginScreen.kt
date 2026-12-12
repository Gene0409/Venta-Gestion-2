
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
fun LoginScreen(
    onIniciarSesion: (String, String) -> Unit,
    error: String?,
    cargando: Boolean,
    requierePrimerAdministrador: Boolean,
    creacionInicialCargando: Boolean,
    mensaje: String?,
    onCrearPrimerAdministrador: (
        String, String, String, String, String, String
    ) -> Unit
) {
    var usuario by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    var nombres by remember { mutableStateOf("") }
    var apellidos by remember { mutableStateOf("") }
    var nuevoUsuario by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var nuevaPassword by remember { mutableStateOf("") }
    var confirmarPassword by remember { mutableStateOf("") }

    var mostrarConfiguracion by remember {
        mutableStateOf(false)
    }

    var errorFormulario by remember {
        mutableStateOf<String?>(null)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "VENTA GESTIÓN",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = "Sistema de gestión y control de ventas",
            style = MaterialTheme.typography.bodyLarge
        )

        Spacer(Modifier.height(28.dp))

        if (requierePrimerAdministrador && mostrarConfiguracion) {

            Text(
                text = "Configuración inicial",
                style = MaterialTheme.typography.headlineSmall
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Registra los datos de la cuenta administradora principal.",
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(Modifier.height(20.dp))

            OutlinedTextField(
                value = nombres,
                onValueChange = { nombres = it },
                label = { Text("Nombres") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                enabled = !creacionInicialCargando
            )

            Spacer(Modifier.height(10.dp))

            OutlinedTextField(
                value = apellidos,
                onValueChange = { apellidos = it },
                label = { Text("Apellidos") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                enabled = !creacionInicialCargando
            )

            Spacer(Modifier.height(10.dp))

            OutlinedTextField(
                value = nuevoUsuario,
                onValueChange = { nuevoUsuario = it },
                label = { Text("Nombre de usuario") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                enabled = !creacionInicialCargando
            )

            Spacer(Modifier.height(10.dp))

            OutlinedTextField(
                value = correo,
                onValueChange = { correo = it },
                label = { Text("Correo electrónico") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                enabled = !creacionInicialCargando
            )

            Spacer(Modifier.height(10.dp))

            OutlinedTextField(
                value = telefono,
                onValueChange = { telefono = it },
                label = { Text("Teléfono (opcional)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                enabled = !creacionInicialCargando
            )

            Spacer(Modifier.height(10.dp))

            OutlinedTextField(
                value = nuevaPassword,
                onValueChange = { nuevaPassword = it },
                label = { Text("Contraseña (mínimo 8 caracteres)") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                enabled = !creacionInicialCargando
            )

            Spacer(Modifier.height(10.dp))

            OutlinedTextField(
                value = confirmarPassword,
                onValueChange = { confirmarPassword = it },
                label = { Text("Confirmar contraseña") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                enabled = !creacionInicialCargando
            )

            if (!errorFormulario.isNullOrBlank()) {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = errorFormulario!!,
                    color = MaterialTheme.colorScheme.error
                )
            }

            if (!mensaje.isNullOrBlank()) {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = mensaje,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(Modifier.height(20.dp))

            Button(
                onClick = {
                    errorFormulario = when {
                        nombres.isBlank() ->
                            "Ingresa tus nombres."

                        apellidos.isBlank() ->
                            "Ingresa tus apellidos."

                        nuevoUsuario.isBlank() ->
                            "Ingresa un nombre de usuario."

                        correo.isBlank() ->
                            "Ingresa un correo electrónico."

                        !correo.contains("@") ->
                            "Ingresa un correo electrónico válido."

                        nuevaPassword.length < 8 ->
                            "La contraseña debe tener al menos 8 caracteres."

                        nuevaPassword != confirmarPassword ->
                            "Las contraseñas no coinciden."

                        else -> null
                    }

                    if (errorFormulario == null) {
                        onCrearPrimerAdministrador(
                            nombres,
                            apellidos,
                            nuevoUsuario,
                            correo,
                            nuevaPassword,
                            telefono
                        )
                    }
                },
                enabled = !creacionInicialCargando,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (creacionInicialCargando) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Crear administrador")
                }
            }

            Spacer(Modifier.height(12.dp))

            TextButton(
                onClick = {
                    mostrarConfiguracion = false
                    errorFormulario = null
                },
                enabled = !creacionInicialCargando,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Volver al inicio de sesión")
            }

        } else {

            Text(
                text = "Iniciar sesión",
                style = MaterialTheme.typography.headlineSmall
            )

            Spacer(Modifier.height(20.dp))

            OutlinedTextField(
                value = usuario,
                onValueChange = { usuario = it },
                label = { Text("Nombre de usuario") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                enabled = !cargando
            )

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Contraseña") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                enabled = !cargando
            )

            if (!error.isNullOrBlank()) {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(Modifier.height(20.dp))

            Button(
                onClick = {
                    onIniciarSesion(usuario.trim(), password)
                },
                enabled = !cargando &&
                        usuario.isNotBlank() &&
                        password.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (cargando) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Iniciar sesión")
                }
            }

            if (requierePrimerAdministrador) {
                Spacer(Modifier.height(20.dp))

                OutlinedButton(
                    onClick = {
                        mostrarConfiguracion = true
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Configurar administrador inicial")
                }
            }
        }
    }
}
