
package com.ventagestion.backend.dto.venta;

import com.ventagestion.backend.enums.EstadoVenta;

public record EstadoVentaEstadisticaResponse(
        EstadoVenta estado,
        long cantidad,
        long montoTotal
) {
}
