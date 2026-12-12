
package com.example.ventagestion2.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ventagestion2.ui.theme.ErrorBackground
import com.example.ventagestion2.ui.theme.ErrorRed
import com.example.ventagestion2.ui.theme.InfoBackground
import com.example.ventagestion2.ui.theme.InfoBlue
import com.example.ventagestion2.ui.theme.SuccessBackground
import com.example.ventagestion2.ui.theme.SuccessGreen
import com.example.ventagestion2.ui.theme.WarningBackground
import com.example.ventagestion2.ui.theme.WarningOrange

@Composable
fun EstadoVentaChip(
    estado: String
) {
    val normalizado = estado.trim().uppercase()

    val (etiqueta, fondo, texto) = when (normalizado) {

        "BORRADOR" -> Triple(
            "Borrador",
            InfoBackground,
            InfoBlue
        )

        "ENVIADA" -> Triple(
            "En revisión",
            WarningBackground,
            WarningOrange
        )

        "APROBADA" -> Triple(
            "Aprobada",
            SuccessBackground,
            SuccessGreen
        )

        "OBSERVADA" -> Triple(
            "Observada",
            WarningBackground,
            WarningOrange
        )

        "RECHAZADA" -> Triple(
            "Rechazada",
            ErrorBackground,
            ErrorRed
        )

        "CANCELADA", "ELIMINADA" -> Triple(
            "Cancelada",
            ErrorBackground,
            ErrorRed
        )

        else -> Triple(
            estado.ifBlank { "Sin estado" },
            MaterialTheme.colorScheme.surfaceVariant,
            MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    Text(
        text = etiqueta,
        modifier = Modifier
            .background(
                color = fondo,
                shape = RoundedCornerShape(50)
            )
            .padding(
                horizontal = 12.dp,
                vertical = 6.dp
            ),
        color = texto,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold
    )
}
