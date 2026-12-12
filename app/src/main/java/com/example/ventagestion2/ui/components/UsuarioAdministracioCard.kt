
package com.example.ventagestion2.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.Composable
import com.example.ventagestion2.data.local.entity.UsuarioEntity

@Composable
fun UsuarioAdministracionCard(
    usuario: UsuarioEntity,
    onEditar: (UsuarioEntity) -> Unit,
    onCambiarEstado: (UsuarioEntity) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                "${usuario.nombres} ${usuario.apellidos}",
                style = MaterialTheme.typography.titleMedium
            )

            Text("Usuario: ${usuario.nombreUsuario}")
            Text("Correo: ${usuario.correo}")
            Text("Teléfono: ${usuario.telefono}")
            Text("Rol: ${usuario.rol}")

            Text(
                if (usuario.activo) "ACTIVO" else "INACTIVO",
                color = if (usuario.activo) {
                    Color(0xFF218838)
                } else {
                    Color(0xFFC62828)
                },
                style = MaterialTheme.typography.labelLarge
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                OutlinedButton(
                    onClick = { onEditar(usuario) }
                ) {
                    Text("Editar")
                }

                Spacer(modifier = Modifier.width(8.dp))

                Button(
                    onClick = { onCambiarEstado(usuario) }
                ) {
                    Text(if (usuario.activo) "Desactivar" else "Activar")
                }
            }
        }
    }
}
