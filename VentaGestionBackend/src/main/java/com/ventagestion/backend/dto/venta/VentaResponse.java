
package com.ventagestion.backend.dto.venta;

import com.ventagestion.backend.entity.Venta;
import com.ventagestion.backend.enums.EstadoVenta;

import java.time.LocalDateTime;

public class VentaResponse {

    private Long id;
    private Long vendedorId;
    private String vendedorNombre;
    private Long supervisorId;
    private String clienteNombre;
    private String clienteContacto;
    private String descripcion;
    private String convenioId;
    private String convenioNombre;
    private String codigoAutorizacion;
    private String comprobanteUri;
    private Integer cantidad;
    private Long precioUnitario;
    private Long montoTotal;
    private EstadoVenta estado;
    private String observacionSupervisor;
    private String observacionVendedor;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;
    private LocalDateTime fechaEnvio;
    private LocalDateTime fechaRevision;

    public VentaResponse() {
    }

    public static VentaResponse desdeEntidad(Venta venta) {
        VentaResponse response = new VentaResponse();

        response.setId(venta.getId());
        response.setVendedorId(venta.getVendedor().getId());
        response.setVendedorNombre(
                venta.getVendedor().getNombres() + " "
                        + venta.getVendedor().getApellidos()
        );

        response.setSupervisorId(
                venta.getSupervisor() != null
                        ? venta.getSupervisor().getId()
                        : null
        );

        response.setClienteNombre(venta.getClienteNombre());
        response.setClienteContacto(venta.getClienteContacto());
        response.setDescripcion(venta.getDescripcion());
        response.setConvenioId(venta.getConvenioId());
        response.setConvenioNombre(venta.getConvenioNombre());
        response.setCodigoAutorizacion(venta.getCodigoAutorizacion());
        response.setComprobanteUri(venta.getComprobanteUri());
        response.setCantidad(venta.getCantidad());
        response.setPrecioUnitario(venta.getPrecioUnitario());
        response.setMontoTotal(venta.getMontoTotal());
        response.setEstado(venta.getEstado());
        response.setObservacionSupervisor(venta.getObservacionSupervisor());
        response.setObservacionVendedor(venta.getObservacionVendedor());
        response.setFechaCreacion(venta.getFechaCreacion());
        response.setFechaActualizacion(venta.getFechaActualizacion());
        response.setFechaEnvio(venta.getFechaEnvio());
        response.setFechaRevision(venta.getFechaRevision());

        return response;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getVendedorId() { return vendedorId; }
    public void setVendedorId(Long vendedorId) { this.vendedorId = vendedorId; }

    public String getVendedorNombre() { return vendedorNombre; }
    public void setVendedorNombre(String vendedorNombre) { this.vendedorNombre = vendedorNombre; }

    public Long getSupervisorId() { return supervisorId; }
    public void setSupervisorId(Long supervisorId) { this.supervisorId = supervisorId; }

    public String getClienteNombre() { return clienteNombre; }
    public void setClienteNombre(String clienteNombre) { this.clienteNombre = clienteNombre; }

    public String getClienteContacto() { return clienteContacto; }
    public void setClienteContacto(String clienteContacto) { this.clienteContacto = clienteContacto; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public String getConvenioId() { return convenioId; }
    public void setConvenioId(String convenioId) { this.convenioId = convenioId; }

    public String getConvenioNombre() { return convenioNombre; }
    public void setConvenioNombre(String convenioNombre) { this.convenioNombre = convenioNombre; }

    public String getCodigoAutorizacion() { return codigoAutorizacion; }
    public void setCodigoAutorizacion(String codigoAutorizacion) { this.codigoAutorizacion = codigoAutorizacion; }

    public String getComprobanteUri() { return comprobanteUri; }
    public void setComprobanteUri(String comprobanteUri) { this.comprobanteUri = comprobanteUri; }

    public Integer getCantidad() { return cantidad; }
    public void setCantidad(Integer cantidad) { this.cantidad = cantidad; }

    public Long getPrecioUnitario() { return precioUnitario; }
    public void setPrecioUnitario(Long precioUnitario) { this.precioUnitario = precioUnitario; }

    public Long getMontoTotal() { return montoTotal; }
    public void setMontoTotal(Long montoTotal) { this.montoTotal = montoTotal; }

    public EstadoVenta getEstado() { return estado; }
    public void setEstado(EstadoVenta estado) { this.estado = estado; }

    public String getObservacionVendedor() { return observacionVendedor; }
    public void setObservacionVendedor(String value) { this.observacionVendedor = value; }

    public String getObservacionSupervisor() { return observacionSupervisor; }
    public void setObservacionSupervisor(String observacionSupervisor) { this.observacionSupervisor = observacionSupervisor; }

    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    public LocalDateTime getFechaActualizacion() { return fechaActualizacion; }
    public void setFechaActualizacion(LocalDateTime fechaActualizacion) { this.fechaActualizacion = fechaActualizacion; }

    public LocalDateTime getFechaEnvio() { return fechaEnvio; }
    public void setFechaEnvio(LocalDateTime fechaEnvio) { this.fechaEnvio = fechaEnvio; }

    public LocalDateTime getFechaRevision() { return fechaRevision; }
    public void setFechaRevision(LocalDateTime fechaRevision) { this.fechaRevision = fechaRevision; }
}
