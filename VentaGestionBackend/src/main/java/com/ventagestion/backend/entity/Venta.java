
package com.ventagestion.backend.entity;

import com.ventagestion.backend.enums.EstadoVenta;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "ventas",
        indexes = {
                @Index(name = "idx_venta_vendedor", columnList = "vendedor_id"),
                @Index(name = "idx_venta_supervisor", columnList = "supervisor_id"),
                @Index(name = "idx_venta_estado", columnList = "estado"),
                @Index(name = "idx_venta_fecha", columnList = "fecha_creacion")
        }
)
public class Venta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vendedor_id", nullable = false)
    private Usuario vendedor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supervisor_id")
    private Usuario supervisor;

    @Column(nullable = false, length = 150)
    private String clienteNombre;

    @Column(length = 100)
    private String clienteContacto = "";

    @Column(nullable = false, length = 1000)
    private String descripcion;

    @Column(length = 50)
    private String convenioId;

    @Column(length = 150)
    private String convenioNombre;

    @Column(length = 100)
    private String codigoAutorizacion;

    @Column(length = 1000)
    private String comprobanteUri;

    @Column(length = 1000)
    private String observacionVendedor;

    @Column(nullable = false)
    private Integer cantidad;

    @Column(nullable = false)
    private Long precioUnitario;

    @Column(nullable = false)
    private Long montoTotal;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoVenta estado = EstadoVenta.BORRADOR;

    @Column(length = 1000)
    private String observacionSupervisor;

    @Column(nullable = false, updatable = false)
    private LocalDateTime fechaCreacion = LocalDateTime.now();

    @Column(nullable = false)
    private LocalDateTime fechaActualizacion = LocalDateTime.now();

    private LocalDateTime fechaEnvio;
    private LocalDateTime fechaRevision;

    public Venta() {
    }

    @PreUpdate
    public void actualizarFecha() {
        this.fechaActualizacion = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Usuario getVendedor() {
        return vendedor;
    }

    public void setVendedor(Usuario vendedor) {
        this.vendedor = vendedor;
    }

    public Usuario getSupervisor() {
        return supervisor;
    }

    public void setSupervisor(Usuario supervisor) {
        this.supervisor = supervisor;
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

    public String getObservacionVendedor() { return observacionVendedor; }
    public void setObservacionVendedor(String observacionVendedor) { this.observacionVendedor = observacionVendedor; }

    public void setComprobanteUri(String comprobanteUri) {
        this.comprobanteUri = comprobanteUri;
    }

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

    public Long getMontoTotal() {
        return montoTotal;
    }

    public void setMontoTotal(Long montoTotal) {
        this.montoTotal = montoTotal;
    }

    public EstadoVenta getEstado() {
        return estado;
    }

    public void setEstado(EstadoVenta estado) {
        this.estado = estado;
    }

    public String getObservacionSupervisor() {
        return observacionSupervisor;
    }

    public void setObservacionSupervisor(String observacionSupervisor) {
        this.observacionSupervisor = observacionSupervisor;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public LocalDateTime getFechaActualizacion() {
        return fechaActualizacion;
    }

    public LocalDateTime getFechaEnvio() {
        return fechaEnvio;
    }

    public void setFechaEnvio(LocalDateTime fechaEnvio) {
        this.fechaEnvio = fechaEnvio;
    }

    public LocalDateTime getFechaRevision() {
        return fechaRevision;
    }

    public void setFechaRevision(LocalDateTime fechaRevision) {
        this.fechaRevision = fechaRevision;
    }
}
