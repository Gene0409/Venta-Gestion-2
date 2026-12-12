
package com.example.ventagestion2.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ventagestion2.data.local.entity.VentaEntity

@Composable
fun EditarVentaScreen(
    venta: VentaEntity,
    onGuardar: (VentaEntity) -> Unit,
    onVolver: () -> Unit
) {
    var cliente by remember(venta.id) {
        mutableStateOf(venta.clienteNombre)
    }
    var contacto by remember(venta.id) {
        mutableStateOf(venta.clienteContacto)
    }
    var descripcion by remember(venta.id) {
        mutableStateOf(venta.descripcion)
    }
    var cantidad by remember(venta.id) {
        mutableStateOf(venta.cantidad.toString())
    }
    var precio by remember(venta.id) {
        mutableStateOf(venta.precioUnitario.toString())
    }
    var observacion by remember(venta.id) {
        mutableStateOf(venta.observacionVendedor.orEmpty())
    }
    var error by remember { mutableStateOf<String?>(null) }

    val cantidadNumero = cantidad.toIntOrNull() ?: 0
    val precioNumero = precio.toLongOrNull() ?: 0L
    val total = cantidadNumero.toLong() * precioNumero

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            "Editar venta #${venta.id}",
            style = MaterialTheme.typography.headlineMedium
        )

        Text("Estado actual: ${venta.estado}")

        OutlinedTextField(
            value = cliente,
            onValueChange = { cliente = it; error = null },
            label = { Text("Nombre del cliente") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = contacto,
            onValueChange = { contacto = it },
            label = { Text("Contacto del cliente") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = descripcion,
            onValueChange = { descripcion = it; error = null },
            label = { Text("Descripción del producto o servicio") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = cantidad,
            onValueChange = { cantidad = it; error = null },
            label = { Text("Cantidad") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = precio,
            onValueChange = { precio = it; error = null },
            label = { Text("Precio unitario en pesos") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = observacion,
            onValueChange = { observacion = it },
            label = { Text("Observación") },
            modifier = Modifier.fillMaxWidth()
        )

        ElevatedCard(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(16.dp)) {
                Text("Total calculado")
                Text(
                    "$${"%,d".format(total)}",
                    style = MaterialTheme.typography.headlineSmall
                )
            }
        }

        error?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
        }

        Button(
            onClick = {
                when {
                    cliente.isBlank() ->
                        error = "Ingresa el nombre del cliente."

                    descripcion.isBlank() ->
                        error = "Ingresa una descripción."

                    cantidadNumero <= 0 ->
                        error = "La cantidad debe ser mayor que cero."

                    precioNumero <= 0 ->
                        error = "El precio debe ser mayor que cero."

                    total <= 0 ->
                        error = "El total de la venta no es válido."

                    else -> onGuardar(
                        venta.copy(
                            clienteNombre = cliente.trim(),
                            clienteContacto = contacto.trim(),
                            descripcion = descripcion.trim(),
                            cantidad = cantidadNumero,
                            precioUnitario = precioNumero,
                            montoTotal = total,
                            observacionVendedor = observacion
                                .trim()
                                .ifBlank { null },
                            fechaActualizacion = System.currentTimeMillis()
                        )
                    )
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Guardar cambios")
        }

        OutlinedButton(
            onClick = onVolver,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Cancelar")
        }
    }
}
