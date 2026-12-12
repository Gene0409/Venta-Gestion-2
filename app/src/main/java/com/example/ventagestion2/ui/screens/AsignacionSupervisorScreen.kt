
package com.example.ventagestion2.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ventagestion2.data.local.entity.UsuarioEntity
import com.example.ventagestion2.viewmodel.AsignacionSupervisorViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AsignacionSupervisorScreen(
    onVolver: () -> Unit,
    viewModel: AsignacionSupervisorViewModel = viewModel()
) {
    val supervisores by viewModel.supervisores.collectAsState()
    val sinSupervisor by viewModel.vendedoresSinSupervisor.collectAsState()
    val asignados by viewModel.vendedoresAsignados.collectAsState()
    val supervisorId by viewModel.supervisorSeleccionado.collectAsState()
    val mensaje by viewModel.mensaje.collectAsState()
    val cargando by viewModel.cargando.collectAsState()

    var menuAbierto by remember {
        mutableStateOf(false)
    }

    val supervisorActual = supervisores.firstOrNull {
        it.id == supervisorId
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Asignación de vendedores",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = "Administra los equipos de trabajo",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(Modifier.height(16.dp))

        Text(
            text = "Selecciona un supervisor",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(Modifier.height(8.dp))

        ExposedDropdownMenuBox(
            expanded = menuAbierto,
            onExpandedChange = {
                menuAbierto = !menuAbierto
            }
        ) {
            OutlinedTextField(
                value = supervisorActual?.let {
                    "${it.nombres} ${it.apellidos}"
                } ?: "Seleccionar supervisor",
                onValueChange = {},
                readOnly = true,
                label = {
                    Text("Supervisor")
                },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(
                        expanded = menuAbierto
                    )
                },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth()
            )

            ExposedDropdownMenu(
                expanded = menuAbierto,
                onDismissRequest = {
                    menuAbierto = false
                }
            ) {
                supervisores.forEach { supervisor ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                "${supervisor.nombres} ${supervisor.apellidos}"
                            )
                        },
                        onClick = {
                            viewModel.seleccionarSupervisor(supervisor.id)
                            menuAbierto = false
                        }
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        mensaje?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(Modifier.height(8.dp))
        }

        if (cargando) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
        }

        if (supervisores.isEmpty()) {
            Text("No hay supervisores activos registrados.")
        } else {
            Text(
                text = "Vendedores sin supervisor (${sinSupervisor.size})",
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(Modifier.height(8.dp))

            if (sinSupervisor.isEmpty()) {
                Text("No hay vendedores disponibles para asignar.")
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 220.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        items = sinSupervisor,
                        key = { it.id }
                    ) { vendedor ->
                        TarjetaVendedorAsignacion(
                            usuario = vendedor,
                            textoBoton = "Asignar",
                            habilitado = !cargando && supervisorActual != null,
                            onAccion = {
                                supervisorActual?.let {
                                    viewModel.asignarVendedor(
                                        vendedor.id,
                                        it.id
                                    )
                                }
                            }
                        )
                    }
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 16.dp)
            )

            Text(
                text = "Vendedores asignados (${asignados.size})",
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(Modifier.height(8.dp))

            if (supervisorId == null) {
                Text("Selecciona un supervisor para consultar sus vendedores.")
            } else if (asignados.isEmpty()) {
                Text("Este supervisor todavía no tiene vendedores asignados.")
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        items = asignados,
                        key = { it.id }
                    ) { vendedor ->
                        TarjetaVendedorAsignacion(
                            usuario = vendedor,
                            textoBoton = "Quitar",
                            habilitado = !cargando,
                            onAccion = {
                                viewModel.quitarAsignacion(vendedor.id)
                            }
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        OutlinedButton(
            onClick = onVolver,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Volver")
        }
    }
}

@Composable
private fun TarjetaVendedorAsignacion(
    usuario: UsuarioEntity,
    textoBoton: String,
    habilitado: Boolean,
    onAccion: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "${usuario.nombres} ${usuario.apellidos}",
                    style = MaterialTheme.typography.titleSmall
                )

                Text(
                    text = usuario.correo,
                    style = MaterialTheme.typography.bodySmall
                )

                Text(
                    text = "@${usuario.nombreUsuario}",
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Button(
                onClick = onAccion,
                enabled = habilitado
            ) {
                Text(textoBoton)
            }
        }
    }
}
