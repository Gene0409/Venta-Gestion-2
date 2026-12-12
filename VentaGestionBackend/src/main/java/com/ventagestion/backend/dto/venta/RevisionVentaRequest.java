
package com.ventagestion.backend.dto.venta;

import com.ventagestion.backend.enums.EstadoVenta;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class RevisionVentaRequest {

    @NotNull(message = "El nuevo estado es obligatorio")
    private EstadoVenta estado;

    @Size(max = 1000, message = "La observación no puede superar los 1000 caracteres")
    private String observacion;

    public RevisionVentaRequest() {
    }

    public EstadoVenta getEstado() {
        return estado;
    }

    public void setEstado(EstadoVenta estado) {
        this.estado = estado;
    }

    public String getObservacion() {
        return observacion;
    }

    public void setObservacion(String observacion) {
        this.observacion = observacion;
    }
}
