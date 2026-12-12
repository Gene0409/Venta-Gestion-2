
package com.ventagestion.backend.service;

import com.ventagestion.backend.dto.venta.EstadoVentaResponse;
import com.ventagestion.backend.dto.venta.RevisionVentaRequest;
import com.ventagestion.backend.dto.venta.VentaResponse;
import com.ventagestion.backend.entity.Usuario;
import com.ventagestion.backend.entity.Venta;
import com.ventagestion.backend.enums.EstadoVenta;
import com.ventagestion.backend.enums.RolUsuario;
import com.ventagestion.backend.repository.UsuarioRepository;
import com.ventagestion.backend.repository.VentaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class RevisionVentaService {

    private final VentaRepository ventaRepository;
    private final UsuarioRepository usuarioRepository;
    private final CambioVentaService cambioVentaService;

    public RevisionVentaService(
            VentaRepository ventaRepository,
            UsuarioRepository usuarioRepository,
            CambioVentaService cambioVentaService
    ) {
        this.ventaRepository = ventaRepository;
        this.usuarioRepository = usuarioRepository;
        this.cambioVentaService = cambioVentaService;
    }

    @Transactional
    public EstadoVentaResponse revisarVenta(
            Long supervisorId,
            Long ventaId,
            RevisionVentaRequest request
    ) {
        Usuario supervisor = buscarUsuario(supervisorId);

        if (supervisor.getRol() != RolUsuario.SUPERVISOR) {
            throw new IllegalArgumentException(
                    "Solo los supervisores pueden revisar ventas"
            );
        }

        if (!Boolean.TRUE.equals(supervisor.getActivo())) {
            throw new IllegalArgumentException(
                    "El supervisor está desactivado"
            );
        }

        Venta venta = buscarVenta(ventaId);

        if (venta.getSupervisor() == null
                || !venta.getSupervisor().getId().equals(supervisorId)) {
            throw new IllegalArgumentException(
                    "Esta venta no pertenece a un vendedor asignado a este supervisor"
            );
        }

        if (venta.getVendedor().getId().equals(supervisorId)) {
            throw new IllegalArgumentException(
                    "No puedes revisar tu propia venta"
            );
        }

        if (venta.getEstado() != EstadoVenta.ENVIADA) {
            throw new IllegalArgumentException(
                    "Solo se pueden revisar ventas enviadas"
            );
        }

        EstadoVenta nuevoEstado = request.getEstado();

        if (nuevoEstado != EstadoVenta.APROBADA
                && nuevoEstado != EstadoVenta.OBSERVADA
                && nuevoEstado != EstadoVenta.RECHAZADA) {
            throw new IllegalArgumentException(
                    "Estado de revisión no permitido"
            );
        }

        if ((nuevoEstado == EstadoVenta.OBSERVADA || nuevoEstado == EstadoVenta.RECHAZADA)
                && (request.getObservacion() == null || request.getObservacion().isBlank())) {
            throw new IllegalArgumentException(
                    nuevoEstado == EstadoVenta.OBSERVADA
                            ? "Debes indicar el motivo de la observación"
                            : "Debes indicar el motivo del rechazo"
            );
        }

        venta.setEstado(nuevoEstado);
        venta.setObservacionSupervisor(request.getObservacion());
        venta.setFechaRevision(LocalDateTime.now());

        ventaRepository.save(venta);
        cambioVentaService.registrar(venta.getId(), supervisorId, "VENTA_" + nuevoEstado.name(),
                request.getObservacion() == null || request.getObservacion().isBlank()
                        ? "El supervisor registró la revisión." : request.getObservacion());

        return new EstadoVentaResponse(
                venta.getId(),
                venta.getEstado(),
                "La revisión de la venta se registró correctamente"
        );
    }

    @Transactional(readOnly = true)
    public List<VentaResponse> listarPendientes(Long supervisorId) {
        Usuario supervisor = buscarUsuario(supervisorId);

        if (supervisor.getRol() != RolUsuario.SUPERVISOR) {
            throw new IllegalArgumentException(
                    "El usuario no es supervisor"
            );
        }

        return ventaRepository.findBySupervisor_IdAndEstado(
                supervisorId,
                EstadoVenta.ENVIADA
        ).stream().map(VentaResponse::desdeEntidad).toList();
    }

    @Transactional(readOnly = true)
    public List<VentaResponse> listarVentasAsignadas(Long supervisorId) {
        Usuario supervisor = buscarUsuario(supervisorId);
        if (supervisor.getRol() != RolUsuario.SUPERVISOR) {
            throw new IllegalArgumentException("El usuario no es supervisor");
        }
        return ventaRepository.findBySupervisor_Id(supervisorId).stream()
                .map(VentaResponse::desdeEntidad).toList();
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
