
package com.example.ventagestion2.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.ventagestion2.domain.model.Convenio
import com.example.ventagestion2.viewmodel.ConvenioViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistrarVentaScreen(
    viewModel: ConvenioViewModel,
    onGuardar: (
        String,
        String,
        String,
        Int,
        Long,
        String,
        String?,
        String?,
        String?,
        String?
    ) -> Unit,
    onVolver: () -> Unit
) {
    val context = LocalContext.current

    val convenios by viewModel.convenios.collectAsState()
    val cargandoConvenios by viewModel.cargando.collectAsState()
    val errorConvenios by viewModel.mensajeError.collectAsState()

    var cliente by remember { mutableStateOf("") }
    var contacto by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var cantidad by remember { mutableStateOf("1") }
    var precio by remember { mutableStateOf("") }
    var observacion by remember { mutableStateOf("") }

    var codigoAutorizacion by remember { mutableStateOf("") }
    var comprobanteUri by remember { mutableStateOf<String?>(null) }

    var convenioSeleccionado by remember {
        mutableStateOf<Convenio?>(null)
    }

    var desplegarConvenios by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }

    val unidades = cantidad.toIntOrNull() ?: 0
    val valor = precio.toLongOrNull() ?: 0L
    val total = unidades.toLong() * valor

    val selectorComprobante =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.OpenDocument()
        ) { uri: Uri? ->

            if (uri != null) {
                try {
                    context.contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                } catch (_: SecurityException) {
                    // El proveedor puede no permitir conservar el permiso.
                }

                comprobanteUri = uri.toString()
            }
        }

    LaunchedEffect(Unit) {
        viewModel.cargarConvenios()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Registrar venta",
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            text = "Datos del cliente",
            style = MaterialTheme.typography.titleMedium
        )

        OutlinedTextField(
            value = cliente,
            onValueChange = {
                cliente = it
                error = ""
            },
            label = { Text("Nombre del cliente *") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        OutlinedTextField(
            value = contacto,
            onValueChange = { contacto = it },
            label = { Text("Teléfono o contacto") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        HorizontalDivider()

        Text(
            text = "Convenio",
            style = MaterialTheme.typography.titleMedium
        )

        if (cargandoConvenios) {
            CircularProgressIndicator()
        }

        errorConvenios?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error
            )
        }

        ExposedDropdownMenuBox(
            expanded = desplegarConvenios,
            onExpandedChange = {
                desplegarConvenios = !desplegarConvenios
            }
        ) {
            OutlinedTextField(
                value = convenioSeleccionado?.nombre ?: "",
                onValueChange = {},
                readOnly = true,
                label = { Text("Seleccionar convenio *") },
                placeholder = { Text("Elige un convenio") },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(
                        expanded = desplegarConvenios
                    )
                },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth()
            )

            ExposedDropdownMenu(
                expanded = desplegarConvenios,
                onDismissRequest = {
                    desplegarConvenios = false
                }
            ) {
                convenios.forEach { convenio ->
                    DropdownMenuItem(
                        text = {
                            Column {
                                Text(convenio.nombre)
                                Text(
                                    text = "${convenio.categoria} · ${convenio.id}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        },
                        onClick = {
                            convenioSeleccionado = convenio
                            desplegarConvenios = false
                            error = ""
                        }
                    )
                }
            }
        }

        convenioSeleccionado?.let { convenio ->
            ElevatedCard(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = convenio.nombre,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text("Código: ${convenio.id}")
                    Text("Categoría: ${convenio.categoria}")
                    Text(
                        "Comisión académica simulada: ${convenio.porcentajeComision}%"
                    )
                }
            }
        }

        OutlinedTextField(
            value = codigoAutorizacion,
            onValueChange = { codigoAutorizacion = it },
            label = { Text("Código de autorización") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        HorizontalDivider()

        Text(
            text = "Producto o servicio",
            style = MaterialTheme.typography.titleMedium
        )

        OutlinedTextField(
            value = descripcion,
            onValueChange = {
                descripcion = it
                error = ""
            },
            label = { Text("Descripción del producto o servicio *") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 2
        )

        OutlinedTextField(
            value = cantidad,
            onValueChange = {
                cantidad = it.filter(Char::isDigit)
                error = ""
            },
            label = { Text("Cantidad *") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        OutlinedTextField(
            value = precio,
            onValueChange = {
                precio = it.filter(Char::isDigit)
                error = ""
            },
            label = { Text("Precio unitario en pesos *") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        OutlinedTextField(
            value = observacion,
            onValueChange = { observacion = it },
            label = { Text("Observaciones adicionales") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 2
        )

        HorizontalDivider()

        Text(
            text = "Comprobante de venta",
            style = MaterialTheme.typography.titleMedium
        )

        OutlinedButton(
            onClick = {
                selectorComprobante.launch(arrayOf("image/jpeg", "image/png", "image/webp"))
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                if (comprobanteUri == null) {
                    "Adjuntar imagen del comprobante"
                } else {
                    "Cambiar comprobante"
                }
            )
        }

        comprobanteUri?.let { uri ->
            AsyncImage(
                model = uri,
                contentDescription = "Comprobante seleccionado",
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 250.dp)
            )

            TextButton(
                onClick = {
                    comprobanteUri = null
                }
            ) {
                Text("Quitar comprobante")
            }
        }

        HorizontalDivider()

        Text(
            text = "Total de la venta: $${"%,d".format(total)}",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary
        )

        if (error.isNotBlank()) {
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error
            )
        }

        Button(
            onClick = {
                when {
                    cliente.isBlank() ->
                        error = "Ingresa el nombre del cliente."

                    convenioSeleccionado == null ->
                        error = "Selecciona un convenio."

                    codigoAutorizacion.isBlank() || codigoAutorizacion.trim().length < 3 ->
                        error = "Ingresa un código de autorización válido (mínimo 3 caracteres)."

                    comprobanteUri.isNullOrBlank() ->
                        error = "Adjunta una imagen del comprobante antes de guardar."

                    descripcion.isBlank() ->
                        error = "Ingresa el producto o servicio."

                    unidades <= 0 ->
                        error = "La cantidad debe ser mayor que cero."

                    valor <= 0 ->
                        error = "El precio debe ser mayor que cero."

                    else -> {
                        val convenio = convenioSeleccionado

                        if (convenio != null) {
                            onGuardar(
                                cliente.trim(),
                                contacto.trim(),
                                descripcion.trim(),
                                unidades,
                                valor,
                                observacion.trim(),
                                convenio.id,
                                convenio.nombre,
                                codigoAutorizacion.trim()
                                    .ifBlank { null },
                                comprobanteUri
                            )
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Guardar venta")
        }

        OutlinedButton(
            onClick = onVolver,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Cancelar")
        }

        Text(
            text = "* Campos obligatorios",
            style = MaterialTheme.typography.bodySmall
        )
    }
}
