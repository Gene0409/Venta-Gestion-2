
package com.ventagestion.backend.repository;

import com.ventagestion.backend.entity.Venta;
import com.ventagestion.backend.enums.EstadoVenta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface VentaRepository extends JpaRepository<Venta, Long> {

    List<Venta> findByVendedor_Id(Long vendedorId);

    List<Venta> findBySupervisor_Id(Long supervisorId);

    List<Venta> findByEstado(EstadoVenta estado);

    List<Venta> findByVendedor_IdAndEstado(
            Long vendedorId,
            EstadoVenta estado
    );

    List<Venta> findBySupervisor_IdAndEstado(
            Long supervisorId,
            EstadoVenta estado
    );

    List<Venta> findAllByOrderByFechaCreacionDesc();

    List<Venta> findByVendedor_IdOrderByFechaCreacionDesc(
            Long vendedorId
    );

    long countByEstado(EstadoVenta estado);

    @Query("""
        SELECT v
        FROM Venta v
        WHERE (:vendedorId IS NULL OR v.vendedor.id = :vendedorId)
          AND (:supervisorId IS NULL OR v.supervisor.id = :supervisorId)
          AND (:estado IS NULL OR v.estado = :estado)
          AND (:desde IS NULL OR v.fechaCreacion >= :desde)
          AND (:hasta IS NULL OR v.fechaCreacion <= :hasta)
        ORDER BY v.fechaCreacion DESC
        """)
    List<Venta> buscarHistorial(
            @Param("vendedorId") Long vendedorId,
            @Param("supervisorId") Long supervisorId,
            @Param("estado") EstadoVenta estado,
            @Param("desde") LocalDateTime desde,
            @Param("hasta") LocalDateTime hasta
    );
}
