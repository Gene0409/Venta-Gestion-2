
package com.example.ventagestion2.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ventagestion2.ui.components.ResumenEstadisticoCard
import java.text.NumberFormat
import java.util.Locale

@Composable
fun DashboardScreen(
    cantidadVentas: Int,
    pendientes: Int,
    aprobadas: Int,
    observadas: Int,
    montoTotal: Long,
    onVolver: () -> Unit
) {
    val moneda = NumberFormat.getCurrencyInstance(Locale("es", "CL"))

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Panel principal",
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            text = "Resumen de actividad de ventas",
            style = MaterialTheme.typography.bodyLarge
        )

        ResumenEstadisticoCard(
            titulo = "Ventas registradas",
            valor = cantidadVentas.toString()
        )

        ResumenEstadisticoCard(
            titulo = "Ventas pendientes",
            valor = pendientes.toString()
        )

        ResumenEstadisticoCard(
            titulo = "Ventas aprobadas",
            valor = aprobadas.toString()
        )

        ResumenEstadisticoCard(
            titulo = "Ventas observadas",
            valor = observadas.toString()
        )

        ResumenEstadisticoCard(
            titulo = "Monto total aprobado",
            valor = moneda.format(montoTotal)
        )

        OutlinedButton(
            onClick = onVolver,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Volver al menú")
        }
    }
}
