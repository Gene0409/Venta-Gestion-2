
package com.ventagestion.backend.dto.venta;

import java.util.List;

public record HistorialVentaResponse(
        long totalVentas,
        long ventasAprobadas,
        long ventasPendientes,
        long ventasObservadas,
        long ventasRechazadas,
        long ventasBorrador,
        long montoAprobado,
        List<VentaResponse> ventas
) {
}
