
package com.ventagestion.backend.service;

import com.ventagestion.backend.dto.venta.VentaRequest;
import com.ventagestion.backend.dto.venta.VentaResponse;
import com.ventagestion.backend.entity.Usuario;
import com.ventagestion.backend.entity.Venta;
import com.ventagestion.backend.enums.EstadoVenta;
import com.ventagestion.backend.enums.RolUsuario;
import com.ventagestion.backend.repository.UsuarioRepository;
import com.ventagestion.backend.repository.VentaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class VentaService {

    private final VentaRepository ventaRepository;
    private final UsuarioRepository usuarioRepository;
    private final CambioVentaService cambioVentaService;

    public VentaService(
            VentaRepository ventaRepository,
            UsuarioRepository usuarioRepository,
            CambioVentaService cambioVentaService
    ) {
        this.ventaRepository = ventaRepository;
        this.usuarioRepository = usuarioRepository;
        this.cambioVentaService = cambioVentaService;
    }

    @Transactional
    public VentaResponse registrarVenta(
            Long vendedorId,
            VentaRequest request
    ) {
        Usuario vendedor = buscarUsuario(vendedorId);

        if (vendedor.getRol() != RolUsuario.VENDEDOR) {
            throw new IllegalArgumentException(
                    "Solo un vendedor puede registrar ventas"
            );
        }

        if (!Boolean.TRUE.equals(vendedor.getActivo())) {
            throw new IllegalArgumentException(
                    "El vendedor está desactivado"
            );
        }

        validarRutaComprobante(request.getComprobanteUri());

        long total = Math.multiplyExact(
                request.getPrecioUnitario(),
                request.getCantidad().longValue()
        );

        Venta venta = new Venta();
        venta.setVendedor(vendedor);
        venta.setSupervisor(vendedor.getSupervisor());
        venta.setClienteNombre(request.getClienteNombre());
        venta.setClienteContacto(request.getClienteContacto());
        venta.setDescripcion(request.getDescripcion());
        venta.setConvenioId(request.getConvenioId());
        venta.setConvenioNombre(request.getConvenioNombre());
        venta.setCodigoAutorizacion(request.getCodigoAutorizacion());
        venta.setComprobanteUri(request.getComprobanteUri());
        venta.setObservacionVendedor(request.getObservacionVendedor());
        venta.setCantidad(request.getCantidad());
        venta.setPrecioUnitario(request.getPrecioUnitario());
        venta.setMontoTotal(total);
        venta.setEstado(EstadoVenta.BORRADOR);

        Venta guardada = ventaRepository.save(venta);
        cambioVentaService.registrar(guardada.getId(), vendedorId, "VENTA_CREADA", "Se registró una nueva venta.");
        return VentaResponse.desdeEntidad(guardada);
    }

    @Transactional
    public void eliminarBorrador(Long ventaId, Long vendedorId) {
        Venta venta = buscarVenta(ventaId);
        if (!venta.getVendedor().getId().equals(vendedorId)) {
            throw new IllegalArgumentException("No puedes eliminar una venta de otro vendedor");
        }
        if (venta.getEstado() != EstadoVenta.BORRADOR) {
            throw new IllegalArgumentException("Solo se pueden eliminar borradores");
        }
        cambioVentaService.eliminarPorVenta(ventaId);
        ventaRepository.delete(venta);
    }

    @Transactional(readOnly = true)
    public List<VentaResponse> listarTodasLasVentas() {
        return ventaRepository.findAllByOrderByFechaCreacionDesc().stream()
                .map(VentaResponse::desdeEntidad).toList();
    }

    @Transactional(readOnly = true)
    public List<VentaResponse> listarVentasDeVendedor(Long vendedorId) {
        return ventaRepository
                .findByVendedor_IdOrderByFechaCreacionDesc(vendedorId)
                .stream()
                .map(VentaResponse::desdeEntidad)
                .toList();
    }

    @Transactional(readOnly = true)
    public VentaResponse obtenerVenta(Long ventaId) {
        return VentaResponse.desdeEntidad(buscarVenta(ventaId));
    }

    @Transactional
    public VentaResponse enviarRevision(
            Long ventaId,
            Long vendedorId
    ) {
        Venta venta = buscarVenta(ventaId);

        if (!venta.getVendedor().getId().equals(vendedorId)) {
            throw new IllegalArgumentException(
                    "No puedes enviar una venta de otro vendedor"
            );
        }

        if (venta.getEstado() != EstadoVenta.BORRADOR
                && venta.getEstado() != EstadoVenta.OBSERVADA) {
            throw new IllegalArgumentException(
                    "La venta no puede enviarse en su estado actual"
            );
        }

        if (venta.getSupervisor() == null) {
            throw new IllegalArgumentException(
                    "El vendedor no tiene un supervisor asignado"
            );
        }
        if (venta.getCodigoAutorizacion() == null || venta.getCodigoAutorizacion().isBlank()) {
            throw new IllegalArgumentException("La venta debe tener un código de autorización");
        }
        if (venta.getComprobanteUri() == null || venta.getComprobanteUri().isBlank()) {
            throw new IllegalArgumentException("La venta debe tener un comprobante adjunto");
        }

        venta.setEstado(EstadoVenta.ENVIADA);
        venta.setFechaEnvio(java.time.LocalDateTime.now());
        venta.setObservacionSupervisor(null);
        Venta guardada = ventaRepository.save(venta);
        cambioVentaService.registrar(guardada.getId(), vendedorId, "VENTA_ENVIADA", "La venta fue enviada a revisión.");
        return VentaResponse.desdeEntidad(guardada);
    }


    @Transactional
    public VentaResponse actualizarVenta(Long ventaId, Long vendedorId, VentaRequest request) {
        Venta venta = buscarVenta(ventaId);
        if (!venta.getVendedor().getId().equals(vendedorId)) {
            throw new IllegalArgumentException("No puedes modificar una venta de otro vendedor");
        }
        if (venta.getEstado() != EstadoVenta.BORRADOR && venta.getEstado() != EstadoVenta.OBSERVADA) {
            throw new IllegalArgumentException("Solo puedes editar ventas en borrador u observadas");
        }
        validarRutaComprobante(request.getComprobanteUri());
        long total = Math.multiplyExact(request.getPrecioUnitario(), request.getCantidad().longValue());
        venta.setClienteNombre(request.getClienteNombre());
        venta.setClienteContacto(request.getClienteContacto());
        venta.setDescripcion(request.getDescripcion());
        venta.setConvenioId(request.getConvenioId());
        venta.setConvenioNombre(request.getConvenioNombre());
        venta.setCodigoAutorizacion(request.getCodigoAutorizacion());
        if (request.getComprobanteUri() != null) venta.setComprobanteUri(request.getComprobanteUri());
        venta.setObservacionVendedor(request.getObservacionVendedor());
        venta.setCantidad(request.getCantidad());
        venta.setPrecioUnitario(request.getPrecioUnitario());
        venta.setMontoTotal(total);
        Venta guardada = ventaRepository.save(venta);
        cambioVentaService.registrar(guardada.getId(), vendedorId, "VENTA_ACTUALIZADA", "Se actualizaron los datos de la venta.");
        return VentaResponse.desdeEntidad(guardada);
    }

    @Transactional(readOnly = true)
    public List<VentaResponse> listarVentasDeSupervisor(Long supervisorId) {
        return ventaRepository.findBySupervisor_Id(supervisorId).stream()
                .sorted((a, b) -> b.getFechaCreacion().compareTo(a.getFechaCreacion()))
                .map(VentaResponse::desdeEntidad).toList();
    }

    private void validarRutaComprobante(String comprobanteUri) {
        if (comprobanteUri == null || !comprobanteUri.startsWith("/api/archivos/")
                || comprobanteUri.contains("..") || comprobanteUri.contains("\\")) {
            throw new IllegalArgumentException(
                    "El comprobante debe haberse cargado previamente en el servidor."
            );
        }
    }

    private Usuario buscarUsuario(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Usuario no encontrado"
                ));
    }

    private Venta buscarVenta(Long id) {
        return ventaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Venta no encontrada"
                ));
    }
}
