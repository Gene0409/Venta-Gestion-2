
package com.ventagestion.backend.repository;

import com.ventagestion.backend.entity.Usuario;
import com.ventagestion.backend.enums.RolUsuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByNombreUsuario(String nombreUsuario);

    Optional<Usuario> findByCorreo(String correo);

    boolean existsByNombreUsuario(String nombreUsuario);

    boolean existsByCorreo(String correo);

    List<Usuario> findByRol(RolUsuario rol);

    List<Usuario> findBySupervisor_Id(Long supervisorId);

    List<Usuario> findByRolAndActivo(RolUsuario rol, Boolean activo);

    List<Usuario> findBySupervisor_IdAndActivo(Long supervisorId, Boolean activo);
}
