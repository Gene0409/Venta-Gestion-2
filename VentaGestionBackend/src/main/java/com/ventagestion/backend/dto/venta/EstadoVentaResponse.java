
package com.ventagestion.backend.dto.venta;

import com.ventagestion.backend.enums.EstadoVenta;

public class EstadoVentaResponse {

    private Long ventaId;
    private EstadoVenta estado;
    private String mensaje;

    public EstadoVentaResponse() {
    }

    public EstadoVentaResponse(
            Long ventaId,
            EstadoVenta estado,
            String mensaje
    ) {
        this.ventaId = ventaId;
        this.estado = estado;
        this.mensaje = mensaje;
    }

    public Long getVentaId() {
        return ventaId;
    }

    public void setVentaId(Long ventaId) {
        this.ventaId = ventaId;
    }

    public EstadoVenta getEstado() {
        return estado;
    }

    public void setEstado(EstadoVenta estado) {
        this.estado = estado;
    }

    public String getMensaje() {
        return mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }
}
