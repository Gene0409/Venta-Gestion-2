
package com.ventagestion.backend.dto.venta;

import com.ventagestion.backend.enums.EstadoVenta;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public class HistorialVentaFiltroRequest {

    private EstadoVenta estado;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate desde;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate hasta;

    public HistorialVentaFiltroRequest() {
    }

    public EstadoVenta getEstado() {
        return estado;
    }

    public void setEstado(EstadoVenta estado) {
        this.estado = estado;
    }

    public LocalDate getDesde() {
        return desde;
    }

    public void setDesde(LocalDate desde) {
        this.desde = desde;
    }

    public LocalDate getHasta() {
        return hasta;
    }

    public void setHasta(LocalDate hasta) {
        this.hasta = hasta;
    }
}
