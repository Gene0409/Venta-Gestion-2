package com.ventagestion.backend.controller;

import com.ventagestion.backend.dto.auth.LoginRequest;
import com.ventagestion.backend.dto.auth.LoginResponse;
import com.ventagestion.backend.dto.usuario.UsuarioResponse;
import com.ventagestion.backend.entity.Usuario;
import com.ventagestion.backend.repository.UsuarioRepository;
import com.ventagestion.backend.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;
    private final UsuarioRepository usuarioRepository;

    public AuthController(AuthService authService, UsuarioRepository usuarioRepository) {
        this.authService = authService;
        this.usuarioRepository = usuarioRepository;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> iniciarSesion(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.iniciarSesion(request));
    }

    @GetMapping("/me")
    public ResponseEntity<UsuarioResponse> actual(Authentication authentication) {
        Usuario usuario = usuarioRepository.findByNombreUsuario(authentication.getName())
                .orElseThrow(() -> new IllegalArgumentException("Usuario autenticado no encontrado"));
        return ResponseEntity.ok(UsuarioResponse.desdeEntidad(usuario));
    }
}
