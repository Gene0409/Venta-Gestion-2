
package com.example.ventagestion2.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ventagestion2.data.local.entity.UsuarioEntity

@Composable
fun VendedorAsignacionCard(
    usuario: UsuarioEntity,
    textoAccion: String,
    onAccion: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "${usuario.nombres} ${usuario.apellidos}",
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    text = usuario.correo,
                    style = MaterialTheme.typography.bodySmall
                )

                Text(
                    text = usuario.nombreUsuario,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Button(onClick = onAccion) {
                Text(textoAccion)
            }
        }
    }
}
