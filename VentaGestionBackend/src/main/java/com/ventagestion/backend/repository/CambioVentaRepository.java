package com.ventagestion.backend.repository;

import com.ventagestion.backend.entity.CambioVenta;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CambioVentaRepository extends JpaRepository<CambioVenta, Long> {
    List<CambioVenta> findByVenta_IdOrderByFechaDesc(Long ventaId);
    List<CambioVenta> findByUsuario_IdOrderByFechaDesc(Long usuarioId);
    List<CambioVenta> findByVenta_Vendedor_IdOrderByFechaDesc(Long vendedorId);
    List<CambioVenta> findByVenta_Supervisor_IdOrderByFechaDesc(Long supervisorId);
    List<CambioVenta> findAllByOrderByFechaDesc();
    void deleteByVenta_Id(Long ventaId);
}
