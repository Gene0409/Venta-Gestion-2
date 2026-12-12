
package com.ventagestion.backend.repository;

import com.ventagestion.backend.entity.Convenio;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ConvenioRepository extends JpaRepository<Convenio, String> {

    List<Convenio> findByActivoTrue();

    List<Convenio> findByCategoriaIgnoreCase(String categoria);

    List<Convenio> findByNombreContainingIgnoreCase(String nombre);
}
