
package com.ventagestion.backend.service;

import com.ventagestion.backend.entity.Venta;
import com.ventagestion.backend.enums.EstadoVenta;
import com.ventagestion.backend.repository.VentaRepository;
import com.ventagestion.backend.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ReporteService {

    private final VentaRepository ventaRepository;
    private final UsuarioRepository usuarioRepository;

    public ReporteService(
            VentaRepository ventaRepository,
            UsuarioRepository usuarioRepository
    ) {
        this.ventaRepository = ventaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> obtenerResumenGeneral() {

        List<Venta> ventas = ventaRepository.findAll();

        long montoTotal = ventas.stream()
                .filter(v -> v.getEstado() == EstadoVenta.APROBADA)
                .mapToLong(Venta::getMontoTotal)
                .sum();

        Map<String, Object> resumen = new LinkedHashMap<>();

        resumen.put("totalUsuarios", usuarioRepository.count());
        resumen.put("totalVentas", ventas.size());
        resumen.put("ventasAprobadas",
                ventaRepository.countByEstado(EstadoVenta.APROBADA));
        resumen.put("ventasPendientes",
                ventaRepository.countByEstado(EstadoVenta.ENVIADA));
        resumen.put("ventasObservadas",
                ventaRepository.countByEstado(EstadoVenta.OBSERVADA));
        resumen.put("ventasRechazadas",
                ventaRepository.countByEstado(EstadoVenta.RECHAZADA));
        resumen.put("montoVentasAprobadas", montoTotal);

        return resumen;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> obtenerResumenVendedor(Long vendedorId) {

        List<Venta> ventas =
                ventaRepository.findByVendedor_Id(vendedorId);

        long montoAprobado = ventas.stream()
                .filter(v -> v.getEstado() == EstadoVenta.APROBADA)
                .mapToLong(Venta::getMontoTotal)
                .sum();

        Map<String, Object> resumen = new LinkedHashMap<>();

        resumen.put("vendedorId", vendedorId);
        resumen.put("totalVentas", ventas.size());
        resumen.put("ventasAprobadas", ventas.stream()
                .filter(v -> v.getEstado() == EstadoVenta.APROBADA)
                .count());
        resumen.put("ventasPendientes", ventas.stream()
                .filter(v -> v.getEstado() == EstadoVenta.ENVIADA)
                .count());
        resumen.put("ventasObservadas", ventas.stream()
                .filter(v -> v.getEstado() == EstadoVenta.OBSERVADA)
                .count());
        resumen.put("montoVentasAprobadas", montoAprobado);

        return resumen;
    }
}
