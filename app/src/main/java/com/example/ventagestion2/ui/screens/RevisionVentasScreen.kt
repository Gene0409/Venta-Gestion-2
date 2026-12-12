
package com.example.ventagestion2.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ventagestion2.data.local.entity.VentaEntity
import com.example.ventagestion2.ui.components.VentaRevisionCard

@Composable
fun RevisionVentasScreen(
    ventas: List<VentaEntity>,
    onVolver: () -> Unit,
    onAprobar: (VentaEntity) -> Unit,
    onObservar: (VentaEntity, String) -> Unit,
    onRechazar: (VentaEntity, String) -> Unit
) {
    var busqueda by remember { mutableStateOf("") }
    val filtradas = remember(ventas, busqueda) {
        ventas.filter {
            busqueda.isBlank() ||
                it.clienteNombre.contains(busqueda, ignoreCase = true) ||
                it.descripcion.contains(busqueda, ignoreCase = true) ||
                it.codigoAutorizacion.orEmpty().contains(busqueda, ignoreCase = true) ||
                it.convenioNombre.orEmpty().contains(busqueda, ignoreCase = true) ||
                it.id.toString().contains(busqueda)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            "Revisión de ventas",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text("Ventas pendientes: ${ventas.size}")
        OutlinedTextField(
            value = busqueda,
            onValueChange = { busqueda = it },
            label = { Text("Buscar por cliente, venta o autorización") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (filtradas.isEmpty()) {
            Text(
                if (ventas.isEmpty()) "No tienes ventas pendientes de revisión." else "No hay ventas que coincidan con la búsqueda.",
                style = MaterialTheme.typography.bodyLarge
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(
                    items = filtradas,
                    key = { it.id }
                ) { venta ->
                    VentaRevisionCard(
                        venta = venta,
                        onAprobar = onAprobar,
                        onObservar = onObservar,
                        onRechazar = onRechazar
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = onVolver,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Volver")
        }
    }
}
