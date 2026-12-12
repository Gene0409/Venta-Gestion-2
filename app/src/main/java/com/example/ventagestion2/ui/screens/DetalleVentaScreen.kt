package com.example.ventagestion2.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.ventagestion2.data.local.entity.VentaEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DetalleVentaScreen(
    venta: VentaEntity,
    onVolver: () -> Unit,
    onEditar: (() -> Unit)? = null,
    onEnviarRevision: (() -> Unit)? = null,
    onEliminar: (() -> Unit)? = null
) {
    var mostrarConfirmacionEliminar by remember {
        mutableStateOf(false)
    }

    val fecha = SimpleDateFormat(
        "dd/MM/yyyy HH:mm",
        Locale("es", "CL")
    ).format(Date(venta.fechaCreacion))

    val estadoColor = when (venta.estado.uppercase()) {
        "APROBADA" -> Color(0xFF218838)
        "OBSERVADA" -> Color(0xFFB7791F)
        "RECHAZADA" -> Color(0xFFC62828)
        else -> Color(0xFF1565C0)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Detalle de venta",
            style = MaterialTheme.typography.headlineMedium
        )

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Venta #${venta.id}",
                    style = MaterialTheme.typography.titleLarge
                )

                HorizontalDivider()

                Text("Cliente: ${venta.clienteNombre}")
                Text("Contacto: ${venta.clienteContacto}")
                Text("Descripción: ${venta.descripcion}")
                Text("Cantidad: ${venta.cantidad}")
                Text("Precio unitario: $${venta.precioUnitario}")

                venta.convenioNombre?.let {
                    Text("Convenio: $it")
                }

                venta.codigoAutorizacion?.let {
                    if (it.isNotBlank()) {
                        Text("Código de autorización: $it")
                    }
                }

                Text(
                    text = "Total: $${venta.montoTotal}",
                    style = MaterialTheme.typography.headlineSmall
                )

                Text(
                    text = "Estado: ${venta.estado}",
                    color = estadoColor,
                    style = MaterialTheme.typography.titleMedium
                )

                Text("Fecha de creación: $fecha")

                venta.observacionSupervisor?.let { observacion ->
                    HorizontalDivider()

                    Text(
                        text = "Observación del supervisor",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Text(text = observacion)
                }
            }
        }

        venta.comprobanteUri
            ?.takeIf { it.isNotBlank() }
            ?.let { uri ->
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Comprobante adjunto",
                            style = MaterialTheme.typography.titleMedium
                        )

                        AsyncImage(
                            model = uri,
                            contentDescription = "Comprobante de la venta",
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 350.dp)
                        )
                    }
                }
            }

        if (
            onEditar != null &&
            (venta.estado == "BORRADOR" || venta.estado == "OBSERVADA")
        ) {
            Button(
                onClick = onEditar,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Editar venta")
            }
        }

        if (
            onEnviarRevision != null &&
            (venta.estado == "BORRADOR" || venta.estado == "OBSERVADA")
        ) {
            Button(
                onClick = onEnviarRevision,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Enviar a revisión")
            }
        }

        if (
            onEliminar != null &&
            venta.estado == "BORRADOR"
        ) {
            OutlinedButton(
                onClick = {
                    mostrarConfirmacionEliminar = true
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text("Eliminar venta")
            }
        }

        OutlinedButton(
            onClick = onVolver,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Volver")
        }
    }

    if (mostrarConfirmacionEliminar) {
        AlertDialog(
            onDismissRequest = {
                mostrarConfirmacionEliminar = false
            },
            title = {
                Text("¿Eliminar esta venta?")
            },
            text = {
                Text(
                    "Se eliminará la venta #${venta.id} del sistema. " +
                            "Esta acción no se puede deshacer."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        mostrarConfirmacionEliminar = false
                        onEliminar?.invoke()
                    }
                ) {
                    Text(
                        text = "Sí, eliminar",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        mostrarConfirmacionEliminar = false
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}