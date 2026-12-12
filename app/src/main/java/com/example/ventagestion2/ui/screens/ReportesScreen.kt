package com.example.ventagestion2.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ventagestion2.data.local.entity.VentaEntity
import com.example.ventagestion2.utils.ComisionUtils

@Composable
fun ReportesScreen(
    ventas: List<VentaEntity>,
    onVolver: () -> Unit,
    ufPesos: Double? = null,
    fechaUf: String? = null,
    cargandoUf: Boolean = false,
    errorUf: String? = null,
    onActualizarUf: () -> Unit = {}
) {
    val aprobadas = ventas.filter {
        it.estado.equals("APROBADA", ignoreCase = true)
    }

    val pendientes = ventas.filter {
        it.estado.equals("ENVIADA", ignoreCase = true)
    }

    val observadas = ventas.filter {
        it.estado.equals("OBSERVADA", ignoreCase = true)
    }

    val rechazadas = ventas.filter {
        it.estado.equals("RECHAZADA", ignoreCase = true)
    }

    val borradores = ventas.filter {
        it.estado.equals("BORRADOR", ignoreCase = true)
    }

    val montoTotal = ventas.sumOf { it.montoTotal }
    val montoAprobado = aprobadas.sumOf { it.montoTotal }

    val comisionSimulada = ComisionUtils.calcularTotalComisiones(
        aprobadas.map { it.montoTotal }
    )

    val porcentajeAprobadas = if (ventas.isNotEmpty()) {
        aprobadas.size.toFloat() / ventas.size.toFloat()
    } else {
        0f
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "Reportes y estadísticas",
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            text = "Resumen de ventas del equipo",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        ElevatedCard(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Indicador externo: Unidad de Fomento (UF)", style = MaterialTheme.typography.titleMedium)
                when {
                    cargandoUf -> LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    ufPesos != null && ufPesos > 0 -> {
                        Text("1 UF = ${ComisionUtils.formatearPesos(ufPesos.toLong())}", style = MaterialTheme.typography.headlineSmall)
                        Text("Monto aprobado: ${"%.2f".format(montoAprobado.toDouble() / ufPesos)} UF")
                        Text("Fecha del indicador: ${fechaUf ?: "No informada"}", style = MaterialTheme.typography.bodySmall)
                        Text("Fuente: mindicador.cl · API REST externa", style = MaterialTheme.typography.bodySmall)
                    }
                    else -> Text(errorUf ?: "Indicador UF no disponible. Comprueba tu conexión a Internet.", color = MaterialTheme.colorScheme.error)
                }
                TextButton(onClick = onActualizarUf, enabled = !cargandoUf) { Text("Actualizar valor UF") }
            }
        }

        IndicadorReporte(
            titulo = "Ventas registradas",
            valor = ventas.size.toString()
        )

        IndicadorReporte(
            titulo = "Monto total registrado",
            valor = ComisionUtils.formatearPesos(montoTotal)
        )

        IndicadorReporte(
            titulo = "Monto aprobado",
            valor = ComisionUtils.formatearPesos(montoAprobado)
        )

        IndicadorReporte(
            titulo = "Comisión simulada (5%)",
            valor = ComisionUtils.formatearPesos(comisionSimulada)
        )

        IndicadorReporte(
            titulo = "Monto después de comisión",
            valor = ComisionUtils.formatearPesos(
                montoAprobado - comisionSimulada
            )
        )

        HorizontalDivider()

        Text(
            text = "Estado de las ventas",
            style = MaterialTheme.typography.titleLarge
        )

        IndicadorReporte("Aprobadas", aprobadas.size.toString())
        IndicadorReporte("Pendientes de revisión", pendientes.size.toString())
        IndicadorReporte("Observadas", observadas.size.toString())
        IndicadorReporte("Rechazadas", rechazadas.size.toString())
        IndicadorReporte("Borradores", borradores.size.toString())

        Text(
            text = "Porcentaje de ventas aprobadas",
            style = MaterialTheme.typography.titleMedium
        )

        LinearProgressIndicator(
            progress = { porcentajeAprobadas },
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
        )

        Text(
            text = "${(porcentajeAprobadas * 100).toInt()}% de las ventas registradas",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(Modifier.height(8.dp))

        OutlinedButton(
            onClick = onVolver,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Volver")
        }
    }
}

@Composable
private fun IndicadorReporte(
    titulo: String,
    valor: String
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = titulo,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(Modifier.width(12.dp))

            Text(
                text = valor,
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}