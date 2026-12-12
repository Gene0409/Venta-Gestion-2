
package com.example.ventagestion2.ui.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable

@Composable
fun ConfirmacionDialog(
    titulo: String,
    mensaje: String,
    textoConfirmar: String = "Confirmar",
    textoCancelar: String = "Cancelar",
    alConfirmar: () -> Unit,
    alCancelar: () -> Unit,
    esDestructiva: Boolean = false
) {
    AlertDialog(
        onDismissRequest = alCancelar,
        title = {
            Text(text = titulo)
        },
        text = {
            Text(text = mensaje)
        },
        confirmButton = {
            TextButton(
                onClick = alConfirmar
            ) {
                Text(
                    text = textoConfirmar,
                    color = if (esDestructiva) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.primary
                    }
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = alCancelar
            ) {
                Text(text = textoCancelar)
            }
        },
        shape = MaterialTheme.shapes.large
    )
}
