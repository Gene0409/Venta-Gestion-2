package com.ventagestion.backend.dto.venta;

import com.ventagestion.backend.entity.CambioVenta;
import java.time.LocalDateTime;

public record CambioVentaResponse(
        Long id, Long ventaId, Long usuarioId, String usuarioNombre,
        String accion, String detalle, LocalDateTime fecha
) {
    public static CambioVentaResponse desdeEntidad(CambioVenta cambio) {
        return new CambioVentaResponse(
                cambio.getId(), cambio.getVenta().getId(), cambio.getUsuario().getId(),
                cambio.getUsuario().getNombres() + " " + cambio.getUsuario().getApellidos(),
                cambio.getAccion(), cambio.getDetalle(), cambio.getFecha()
        );
    }
}
