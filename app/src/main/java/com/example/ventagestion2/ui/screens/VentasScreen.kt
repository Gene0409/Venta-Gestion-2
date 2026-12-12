
package com.example.ventagestion2.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ventagestion2.data.local.entity.VentaEntity

@Composable
fun VentasScreen(
    ventas: List<VentaEntity>,
    onRegistrar: () -> Unit,
    onSeleccionar: (VentaEntity) -> Unit,
    onVolver: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            "Mis ventas",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(Modifier.height(12.dp))

        Button(
            onClick = onRegistrar,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Registrar nueva venta")
        }

        Text("Ventas registradas: ${ventas.size}")

        Spacer(Modifier.height(12.dp))

        if (ventas.isEmpty()) {
            Text("Todavía no tienes ventas registradas.")
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(ventas, key = { it.id }) { venta ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { onSeleccionar(venta) }
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                "Venta #${venta.id}",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text("Cliente: ${venta.clienteNombre}")
                            Text("Producto: ${venta.descripcion}")
                            Text("Total: $${venta.montoTotal}")
                            Text("Estado: ${venta.estado}")
                            Text("Ver detalle →", color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }

        OutlinedButton(
            onClick = onVolver,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Volver")
        }
    }
}
