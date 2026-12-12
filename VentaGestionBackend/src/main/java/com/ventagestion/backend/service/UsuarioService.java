
package com.ventagestion.backend.service;

import com.ventagestion.backend.dto.usuario.UsuarioRequest;
import com.ventagestion.backend.dto.usuario.UsuarioCrearRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.ventagestion.backend.dto.usuario.UsuarioResponse;
import com.ventagestion.backend.entity.Usuario;
import com.ventagestion.backend.enums.RolUsuario;
import com.ventagestion.backend.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UsuarioResponse crearUsuario(UsuarioCrearRequest request) {
        if (usuarioRepository.existsByNombreUsuario(request.getNombreUsuario())) {
            throw new IllegalArgumentException("El nombre de usuario ya está registrado");
        }
        if (usuarioRepository.existsByCorreo(request.getCorreo())) {
            throw new IllegalArgumentException("El correo ya está registrado");
        }
        Usuario usuario = new Usuario();
        usuario.setNombres(request.getNombres());
        usuario.setApellidos(request.getApellidos());
        usuario.setNombreUsuario(request.getNombreUsuario());
        usuario.setCorreo(request.getCorreo());
        usuario.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        usuario.setRol(request.getRol());
        usuario.setTelefono(request.getTelefono() == null ? "" : request.getTelefono());
        usuario.setActivo(true);
        if (request.getRol() == RolUsuario.VENDEDOR && request.getSupervisorId() != null) {
            asignarSupervisor(usuario, request.getSupervisorId());
        } else if (request.getSupervisorId() != null) {
            throw new IllegalArgumentException("Solo los vendedores pueden tener supervisor asignado");
        }
        return UsuarioResponse.desdeEntidad(usuarioRepository.save(usuario));
    }

    @Transactional
    public void cambiarPassword(Long usuarioId, String nuevaPassword) {
        Usuario usuario = buscarUsuario(usuarioId);
        usuario.setPasswordHash(passwordEncoder.encode(nuevaPassword));
        usuarioRepository.save(usuario);
    }

    @Transactional
    public void activarUsuario(Long id) {
        Usuario usuario = buscarUsuario(id);
        usuario.setActivo(true);
        usuarioRepository.save(usuario);
    }

    @Transactional
    public void quitarSupervisor(Long vendedorId) {
        Usuario vendedor = buscarUsuario(vendedorId);
        if (vendedor.getRol() != RolUsuario.VENDEDOR) {
            throw new IllegalArgumentException("Solo los vendedores tienen supervisor asignado");
        }
        vendedor.setSupervisor(null);
        usuarioRepository.save(vendedor);
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listarUsuarios() {
        return usuarioRepository.findAll()
                .stream()
                .map(UsuarioResponse::desdeEntidad)
                .toList();
    }

    @Transactional(readOnly = true)
    public UsuarioResponse obtenerUsuario(Long id) {
        return UsuarioResponse.desdeEntidad(buscarUsuario(id));
    }

    @Transactional
    public UsuarioResponse actualizarUsuario(
            Long id,
            UsuarioRequest request
    ) {
        Usuario usuario = buscarUsuario(id);

        usuarioRepository.findByNombreUsuario(request.getNombreUsuario())
                .filter(otro -> !otro.getId().equals(id))
                .ifPresent(otro -> {
                    throw new IllegalArgumentException(
                            "El nombre de usuario ya está ocupado"
                    );
                });

        usuarioRepository.findByCorreo(request.getCorreo())
                .filter(otro -> !otro.getId().equals(id))
                .ifPresent(otro -> {
                    throw new IllegalArgumentException(
                            "El correo ya está registrado"
                    );
                });

        usuario.setNombres(request.getNombres());
        usuario.setApellidos(request.getApellidos());
        usuario.setNombreUsuario(request.getNombreUsuario());
        usuario.setCorreo(request.getCorreo());
        usuario.setRol(request.getRol());
        usuario.setTelefono(request.getTelefono());

        if (request.getActivo() != null) {
            usuario.setActivo(request.getActivo());
        }

        if (request.getSupervisorId() != null) {
            asignarSupervisor(usuario, request.getSupervisorId());
        } else if (usuario.getRol() != RolUsuario.VENDEDOR) {
            usuario.setSupervisor(null);
        }

        return UsuarioResponse.desdeEntidad(
                usuarioRepository.save(usuario)
        );
    }

    @Transactional
    public UsuarioResponse asignarSupervisor(
            Long vendedorId,
            Long supervisorId
    ) {
        Usuario vendedor = buscarUsuario(vendedorId);

        if (vendedor.getRol() != RolUsuario.VENDEDOR) {
            throw new IllegalArgumentException(
                    "Solo se puede asignar un supervisor a un vendedor"
            );
        }

        asignarSupervisor(vendedor, supervisorId);

        return UsuarioResponse.desdeEntidad(
                usuarioRepository.save(vendedor)
        );
    }

    @Transactional
    public void desactivarUsuario(Long id) {
        Usuario usuario = buscarUsuario(id);
        usuario.setActivo(false);
        usuarioRepository.save(usuario);
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listarVendedoresDeSupervisor(
            Long supervisorId
    ) {
        Usuario supervisor = buscarUsuario(supervisorId);

        if (supervisor.getRol() != RolUsuario.SUPERVISOR) {
            throw new IllegalArgumentException(
                    "El usuario indicado no es supervisor"
            );
        }

        return usuarioRepository
                .findBySupervisor_IdAndActivo(supervisorId, true)
                .stream()
                .map(UsuarioResponse::desdeEntidad)
                .toList();
    }

    private Usuario buscarUsuario(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No existe el usuario con ID: " + id
                ));
    }

    private void asignarSupervisor(
            Usuario vendedor,
            Long supervisorId
    ) {
        Usuario supervisor = buscarUsuario(supervisorId);

        if (supervisor.getRol() != RolUsuario.SUPERVISOR) {
            throw new IllegalArgumentException(
                    "El usuario asignado no tiene el rol SUPERVISOR"
            );
        }

        if (!Boolean.TRUE.equals(supervisor.getActivo())) {
            throw new IllegalArgumentException(
                    "El supervisor está desactivado"
            );
        }

        vendedor.setSupervisor(supervisor);
    }
}
