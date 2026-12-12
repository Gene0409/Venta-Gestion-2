package com.ventagestion.backend.service;

import com.ventagestion.backend.dto.venta.CambioVentaResponse;
import com.ventagestion.backend.entity.CambioVenta;
import com.ventagestion.backend.entity.Usuario;
import com.ventagestion.backend.entity.Venta;
import com.ventagestion.backend.enums.RolUsuario;
import com.ventagestion.backend.repository.CambioVentaRepository;
import com.ventagestion.backend.repository.UsuarioRepository;
import com.ventagestion.backend.repository.VentaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class CambioVentaService {
    private final CambioVentaRepository cambioRepository;
    private final VentaRepository ventaRepository;
    private final UsuarioRepository usuarioRepository;

    public CambioVentaService(CambioVentaRepository cambioRepository,
                              VentaRepository ventaRepository,
                              UsuarioRepository usuarioRepository) {
        this.cambioRepository = cambioRepository;
        this.ventaRepository = ventaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional
    public void registrar(Long ventaId, Long usuarioId, String accion, String detalle) {
        Venta venta = ventaRepository.findById(ventaId)
                .orElseThrow(() -> new IllegalArgumentException("Venta no encontrada"));
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));
        CambioVenta cambio = new CambioVenta();
        cambio.setVenta(venta);
        cambio.setUsuario(usuario);
        cambio.setAccion(accion);
        cambio.setDetalle(detalle == null || detalle.isBlank() ? accion : detalle);
        cambioRepository.save(cambio);
    }

    @Transactional
    public void eliminarPorVenta(Long ventaId) { cambioRepository.deleteByVenta_Id(ventaId); }

    @Transactional(readOnly = true)
    public List<CambioVentaResponse> porVenta(Long ventaId, Usuario actual) {
        Venta venta = ventaRepository.findById(ventaId)
                .orElseThrow(() -> new IllegalArgumentException("Venta no encontrada"));
        boolean permitido = actual.getRol() == RolUsuario.ADMINISTRADOR
                || actual.getRol() == RolUsuario.AUDITOR
                || venta.getVendedor().getId().equals(actual.getId())
                || (venta.getSupervisor() != null && venta.getSupervisor().getId().equals(actual.getId()));
        if (!permitido) throw new IllegalArgumentException("No tienes permiso para consultar este historial");
        return cambioRepository.findByVenta_IdOrderByFechaDesc(ventaId)
                .stream().map(CambioVentaResponse::desdeEntidad).toList();
    }

    @Transactional(readOnly = true)
    public List<CambioVentaResponse> paraUsuario(Usuario actual) {
        List<CambioVenta> lista = switch (actual.getRol()) {
            case ADMINISTRADOR -> cambioRepository.findAllByOrderByFechaDesc();
            case VENDEDOR -> cambioRepository.findByVenta_Vendedor_IdOrderByFechaDesc(actual.getId());
            case SUPERVISOR -> cambioRepository.findByVenta_Supervisor_IdOrderByFechaDesc(actual.getId());
            case AUDITOR -> cambioRepository.findAllByOrderByFechaDesc();
        };
        return lista.stream().map(CambioVentaResponse::desdeEntidad).toList();
    }
}
