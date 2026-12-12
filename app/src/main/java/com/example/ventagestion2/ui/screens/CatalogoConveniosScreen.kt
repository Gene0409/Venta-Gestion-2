
package com.example.ventagestion2.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ventagestion2.domain.model.Convenio
import com.example.ventagestion2.viewmodel.ConvenioViewModel

@Composable
fun CatalogoConveniosScreen(
    viewModel: ConvenioViewModel,
    onVolver: () -> Unit
) {
    val convenios by viewModel.convenios.collectAsState()
    val cargando by viewModel.cargando.collectAsState()
    val mensajeError by viewModel.mensajeError.collectAsState()

    var busqueda by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Catálogo de convenios",
            style = MaterialTheme.typography.headlineSmall
        )

        OutlinedTextField(
            value = busqueda,
            onValueChange = {
                busqueda = it
                viewModel.buscarConvenios(it)
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Buscar convenio") },
            singleLine = true
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = {
                    busqueda = ""
                    viewModel.limpiarBusqueda()
                }
            ) {
                Text("Todos")
            }

            OutlinedButton(
                onClick = {
                    busqueda = ""
                    viewModel.filtrarPorCategoria("Dental")
                }
            ) {
                Text("Dental")
            }

            OutlinedButton(
                onClick = {
                    busqueda = ""
                    viewModel.filtrarPorCategoria("Automotriz")
                }
            ) {
                Text("Automotriz")
            }
        }

        if (cargando) {
            CircularProgressIndicator()
        }

        mensajeError?.let { mensaje ->
            Text(
                text = mensaje,
                color = MaterialTheme.colorScheme.error
            )
        }

        if (!cargando && convenios.isEmpty()) {
            Text("No se encontraron convenios.")
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(
                items = convenios,
                key = { it.id }
            ) { convenio ->
                ConvenioCard(convenio = convenio)
            }
        }

        Button(
            onClick = onVolver,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Volver")
        }
    }
}

@Composable
private fun ConvenioCard(
    convenio: Convenio
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = convenio.nombre,
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = "Código: ${convenio.id}",
                style = MaterialTheme.typography.bodySmall
            )

            Text(
                text = "Categoría: ${convenio.categoria}",
                style = MaterialTheme.typography.bodyMedium
            )

            Text(
                text = convenio.descripcion,
                style = MaterialTheme.typography.bodyMedium
            )

            Text(
                text = "Comisión simulada: ${convenio.porcentajeComision}%",
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}
