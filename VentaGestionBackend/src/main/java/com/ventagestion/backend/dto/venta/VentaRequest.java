
package com.ventagestion.backend.dto.venta;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public class VentaRequest {

    @NotBlank(message = "El nombre del cliente es obligatorio")
    @Size(max = 150, message = "El nombre del cliente no puede superar los 150 caracteres")
    private String clienteNombre;

    @Size(max = 100, message = "El contacto no puede superar los 100 caracteres")
    private String clienteContacto = "";

    @NotBlank(message = "La descripción es obligatoria")
    @Size(max = 1000, message = "La descripción no puede superar los 1000 caracteres")
    private String descripcion;

    @Size(max = 50, message = "El identificador del convenio no puede superar los 50 caracteres")
    private String convenioId;

    @Size(max = 150, message = "El nombre del convenio no puede superar los 150 caracteres")
    private String convenioNombre;

    @NotBlank(message = "El código de autorización es obligatorio")
    @Size(min = 3, max = 100, message = "El código de autorización debe tener entre 3 y 100 caracteres")
    private String codigoAutorizacion;

    @NotBlank(message = "Debes adjuntar el comprobante de la venta")
    @Size(max = 1000, message = "La dirección del comprobante no puede superar los 1000 caracteres")
    private String comprobanteUri;

    @Size(max = 1000, message = "La observación no puede superar los 1000 caracteres")
    private String observacionVendedor;

    @NotNull(message = "La cantidad es obligatoria")
    @Min(value = 1, message = "La cantidad debe ser al menos 1")
    private Integer cantidad;

    @NotNull(message = "El precio unitario es obligatorio")
    @Positive(message = "El precio unitario debe ser mayor que cero")
    private Long precioUnitario;

    public VentaRequest() {
    }

    public String getClienteNombre() {
        return clienteNombre;
    }

    public void setClienteNombre(String clienteNombre) {
        this.clienteNombre = clienteNombre;
    }

    public String getClienteContacto() {
        return clienteContacto;
    }

    public void setClienteContacto(String clienteContacto) {
        this.clienteContacto = clienteContacto;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getConvenioId() {
        return convenioId;
    }

    public void setConvenioId(String convenioId) {
        this.convenioId = convenioId;
    }

    public String getConvenioNombre() {
        return convenioNombre;
    }

    public void setConvenioNombre(String convenioNombre) {
        this.convenioNombre = convenioNombre;
    }

    public String getCodigoAutorizacion() {
        return codigoAutorizacion;
    }

    public void setCodigoAutorizacion(String codigoAutorizacion) {
        this.codigoAutorizacion = codigoAutorizacion;
    }

    public String getComprobanteUri() {
        return comprobanteUri;
    }

    public void setComprobanteUri(String comprobanteUri) {
        this.comprobanteUri = comprobanteUri;
    }

    public String getObservacionVendedor() { return observacionVendedor; }
    public void setObservacionVendedor(String value) { this.observacionVendedor = value; }

    public Integer getCantidad() {
        return cantidad;
    }

    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }

    public Long getPrecioUnitario() {
        return precioUnitario;
    }

    public void setPrecioUnitario(Long precioUnitario) {
        this.precioUnitario = precioUnitario;
    }
}
