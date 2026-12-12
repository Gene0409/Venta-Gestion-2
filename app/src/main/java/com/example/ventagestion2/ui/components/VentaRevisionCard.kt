package com.example.ventagestion2.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.ventagestion2.data.local.entity.VentaEntity
import com.example.ventagestion2.data.remote.RetrofitClient



@Composable
fun VentaRevisionCard(
    venta: VentaEntity,
    onAprobar: (VentaEntity) -> Unit,
    onObservar: (VentaEntity, String) -> Unit,
    onRechazar: (VentaEntity, String) -> Unit
) {
    var mostrarDialogo by remember { mutableStateOf(false) }
    var accionSeleccionada by remember { mutableStateOf("") }
    var observacion by remember { mutableStateOf("") }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Venta #${venta.id}", style = MaterialTheme.typography.titleLarge)
            Text("Cliente: ${venta.clienteNombre}")
            Text("Contacto: ${venta.clienteContacto}")
            Text("Descripción: ${venta.descripcion}")
            Text("Vendedor ID: ${venta.vendedorId}")
            Text("Convenio: ${venta.convenioNombre ?: "Sin convenio"}")
            Text("Código de autorización: ${venta.codigoAutorizacion ?: "No informado"}")
            venta.observacionVendedor?.takeIf { it.isNotBlank() }?.let {
                Text("Observaciones del vendedor: $it")
            }
            venta.comprobanteUri?.takeIf { it.isNotBlank() }?.let { comprobante ->
                val urlComprobante = if (comprobante.startsWith("http://") || comprobante.startsWith("https://")) {
                    comprobante
                } else {
                    RetrofitClient.BASE_URL.trimEnd('/') + "/" + comprobante.trimStart('/')
                }
                Text("Comprobante adjunto", style = MaterialTheme.typography.titleSmall)
                AsyncImage(
                    model = urlComprobante,
                    contentDescription = "Comprobante de venta #${venta.id}",
                    modifier = Modifier.fillMaxWidth().heightIn(max = 260.dp)
                )
            } ?: Text("Sin comprobante adjunto", color = MaterialTheme.colorScheme.error)
            Text("Cantidad: ${venta.cantidad}")
            Text("Precio unitario: $${venta.precioUnitario}")
            Text("Total: $${venta.montoTotal}", style = MaterialTheme.typography.titleMedium)
            Text("Estado: ${venta.estado}", color = Color(0xFFB7791F))

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { onAprobar(venta) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Aprobar")
                }

                OutlinedButton(
                    onClick = {
                        accionSeleccionada = "OBSERVAR"
                        observacion = ""
                        mostrarDialogo = true
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Observar")
                }
            }

            OutlinedButton(
                onClick = {
                    accionSeleccionada = "RECHAZAR"
                    observacion = ""
                    mostrarDialogo = true
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Rechazar")
            }
        }
    }

    if (mostrarDialogo) {
        ObservacionVentaDialog(
            titulo = if (accionSeleccionada == "OBSERVAR") {
                "Observar venta"
            } else {
                "Rechazar venta"
            },
            observacion = observacion,
            onObservacionChange = { observacion = it },
            onConfirmar = {
                if (observacion.isNotBlank()) {
                    if (accionSeleccionada == "OBSERVAR") {
                        onObservar(venta, observacion.trim())
                    } else {
                        onRechazar(venta, observacion.trim())
                    }
                    mostrarDialogo = false
                }
            },
            onCancelar = { mostrarDialogo = false }
        )
    }
}
