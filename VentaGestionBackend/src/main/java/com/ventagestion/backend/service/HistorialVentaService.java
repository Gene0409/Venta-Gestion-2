
package com.ventagestion.backend.service;

import com.ventagestion.backend.dto.venta.HistorialVentaFiltroRequest;
import com.ventagestion.backend.dto.venta.HistorialVentaResponse;
import com.ventagestion.backend.dto.venta.VentaResponse;
import com.ventagestion.backend.entity.Usuario;
import com.ventagestion.backend.entity.Venta;
import com.ventagestion.backend.enums.EstadoVenta;
import com.ventagestion.backend.enums.RolUsuario;
import com.ventagestion.backend.exception.OperacionNoPermitidaException;
import com.ventagestion.backend.repository.VentaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class HistorialVentaService {

    private final VentaRepository ventaRepository;

    public HistorialVentaService(VentaRepository ventaRepository) {
        this.ventaRepository = ventaRepository;
    }

    @Transactional(readOnly = true)
    public HistorialVentaResponse obtenerHistorial(
            Usuario usuario,
            HistorialVentaFiltroRequest filtro
    ) {
        if (filtro.getDesde() != null
                && filtro.getHasta() != null
                && filtro.getDesde().isAfter(filtro.getHasta())) {
            throw new IllegalArgumentException(
                    "La fecha inicial no puede ser posterior a la fecha final"
            );
        }

        Long vendedorId = null;
        Long supervisorId = null;

        if (usuario.getRol() == RolUsuario.VENDEDOR) {
            vendedorId = usuario.getId();

        } else if (usuario.getRol() == RolUsuario.SUPERVISOR) {
            supervisorId = usuario.getId();

        } else if (usuario.getRol() != RolUsuario.ADMINISTRADOR) {
            throw new OperacionNoPermitidaException(
                    "No tienes permiso para consultar el historial"
            );
        }

        LocalDateTime desde = filtro.getDesde() != null
                ? filtro.getDesde().atStartOfDay()
                : null;

        LocalDateTime hasta = filtro.getHasta() != null
                ? filtro.getHasta().plusDays(1).atStartOfDay().minusNanos(1)
                : null;

        List<Venta> resultados = ventaRepository.buscarHistorial(
                vendedorId,
                supervisorId,
                filtro.getEstado(),
                desde,
                hasta
        );

        List<VentaResponse> ventas = resultados.stream()
                .map(VentaResponse::desdeEntidad)
                .toList();

        long aprobadas = contar(resultados, EstadoVenta.APROBADA);
        long pendientes = contar(resultados, EstadoVenta.ENVIADA);
        long observadas = contar(resultados, EstadoVenta.OBSERVADA);
        long rechazadas = contar(resultados, EstadoVenta.RECHAZADA);
        long borradores = contar(resultados, EstadoVenta.BORRADOR);

        long montoAprobado = resultados.stream()
                .filter(v -> v.getEstado() == EstadoVenta.APROBADA)
                .mapToLong(Venta::getMontoTotal)
                .sum();

        return new HistorialVentaResponse(
                resultados.size(),
                aprobadas,
                pendientes,
                observadas,
                rechazadas,
                borradores,
                montoAprobado,
                ventas
        );
    }

    private long contar(List<Venta> ventas, EstadoVenta estado) {
        return ventas.stream()
                .filter(v -> v.getEstado() == estado)
                .count();
    }
}
