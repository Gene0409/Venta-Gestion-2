
package com.ventagestion.backend.service;

import com.ventagestion.backend.dto.auth.LoginRequest;
import com.ventagestion.backend.dto.auth.LoginResponse;
import com.ventagestion.backend.dto.auth.UsuarioRegistroRequest;
import com.ventagestion.backend.entity.Usuario;
import com.ventagestion.backend.enums.RolUsuario;
import com.ventagestion.backend.exception.OperacionNoPermitidaException;
import com.ventagestion.backend.repository.UsuarioRepository;
import com.ventagestion.backend.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService
    ) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @Transactional
    public Usuario registrar(UsuarioRegistroRequest request) {

        if (request.getRol() != RolUsuario.VENDEDOR) {
            throw new OperacionNoPermitidaException(
                    "El registro público solo permite crear usuarios con rol VENDEDOR"
            );
        }

        if (request.getSupervisorId() != null) {
            throw new OperacionNoPermitidaException(
                    "El supervisor debe ser asignado por un administrador"
            );
        }

        if (usuarioRepository.existsByNombreUsuario(
                request.getNombreUsuario()
        )) {
            throw new IllegalArgumentException(
                    "El nombre de usuario ya está registrado"
            );
        }

        if (usuarioRepository.existsByCorreo(request.getCorreo())) {
            throw new IllegalArgumentException(
                    "El correo ya está registrado"
            );
        }

        Usuario usuario = new Usuario();
        usuario.setNombres(request.getNombres());
        usuario.setApellidos(request.getApellidos());
        usuario.setNombreUsuario(request.getNombreUsuario());
        usuario.setCorreo(request.getCorreo());
        usuario.setPasswordHash(
                passwordEncoder.encode(request.getPassword())
        );
        usuario.setRol(RolUsuario.VENDEDOR);
        usuario.setTelefono(request.getTelefono());
        usuario.setActivo(true);
        usuario.setSupervisor(null);

        return usuarioRepository.save(usuario);
    }

    @Transactional(readOnly = true)
    public LoginResponse iniciarSesion(LoginRequest request) {

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getNombreUsuario(),
                        request.getPassword()
                )
        );

        Usuario usuario = usuarioRepository
                .findByNombreUsuario(request.getNombreUsuario())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Usuario no encontrado"
                ));

        if (!Boolean.TRUE.equals(usuario.getActivo())) {
            throw new OperacionNoPermitidaException(
                    "El usuario se encuentra desactivado"
            );
        }

        String token = jwtService.generarToken(
                usuario.getNombreUsuario()
        );

        return new LoginResponse(
                token,
                usuario.getId(),
                usuario.getNombreUsuario(),
                usuario.getNombres(),
                usuario.getApellidos(),
                usuario.getCorreo(),
                usuario.getRol()
        );
    }
}
