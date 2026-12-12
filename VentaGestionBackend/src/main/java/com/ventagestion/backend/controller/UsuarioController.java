
package com.ventagestion.backend.controller;

import com.ventagestion.backend.dto.usuario.AsignarSupervisorRequest;
import com.ventagestion.backend.dto.usuario.UsuarioRequest;
import com.ventagestion.backend.dto.usuario.UsuarioResponse;
import com.ventagestion.backend.dto.usuario.UsuarioCrearRequest;
import com.ventagestion.backend.dto.usuario.CambiarPasswordRequest;
import com.ventagestion.backend.entity.Usuario;
import com.ventagestion.backend.enums.RolUsuario;
import com.ventagestion.backend.repository.UsuarioRepository;
import com.ventagestion.backend.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final UsuarioRepository usuarioRepository;

    public UsuarioController(
            UsuarioService usuarioService,
            UsuarioRepository usuarioRepository
    ) {
        this.usuarioService = usuarioService;
        this.usuarioRepository = usuarioRepository;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<UsuarioResponse> crear(
            @Valid @RequestBody UsuarioCrearRequest request,
            Authentication authentication
    ) {
        if (!esAdministrador(authentication)) return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        return ResponseEntity.status(HttpStatus.CREATED).body(usuarioService.crearUsuario(request));
    }

    @PutMapping("/{id}/password")
    public ResponseEntity<Void> cambiarPassword(
            @PathVariable Long id,
            @Valid @RequestBody CambiarPasswordRequest request,
            Authentication authentication
    ) {
        Usuario actual = usuarioActual(authentication);
        if (!actual.getId().equals(id) && actual.getRol() != RolUsuario.ADMINISTRADOR) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        usuarioService.cambiarPassword(id, request.getNuevaPassword());
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<List<UsuarioResponse>> listar(
            Authentication authentication
    ) {
        if (!esAdministrador(authentication)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        return ResponseEntity.ok(usuarioService.listarUsuarios());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<UsuarioResponse> obtener(
            @PathVariable Long id,
            Authentication authentication
    ) {
        if (!esAdministrador(authentication)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        return ResponseEntity.ok(usuarioService.obtenerUsuario(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<UsuarioResponse> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody UsuarioRequest request,
            Authentication authentication
    ) {
        if (!esAdministrador(authentication)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        return ResponseEntity.ok(
                usuarioService.actualizarUsuario(id, request)
        );
    }

    @PutMapping("/{vendedorId}/supervisor")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<UsuarioResponse> asignarSupervisor(
            @PathVariable Long vendedorId,
            @Valid @RequestBody AsignarSupervisorRequest request,
            Authentication authentication
    ) {
        if (!esAdministrador(authentication)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        return ResponseEntity.ok(
                usuarioService.asignarSupervisor(
                        vendedorId,
                        request.getSupervisorId()
                )
        );
    }

    @PatchMapping("/{id}/activar")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<Void> activar(@PathVariable Long id, Authentication authentication) {
        if (!esAdministrador(authentication)) return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        usuarioService.activarUsuario(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}/supervisor")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<Void> quitarSupervisor(@PathVariable Long id, Authentication authentication) {
        if (!esAdministrador(authentication)) return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        usuarioService.quitarSupervisor(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/desactivar")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<Void> desactivar(
            @PathVariable Long id,
            Authentication authentication
    ) {
        if (!esAdministrador(authentication)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        usuarioService.desactivarUsuario(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/mis-vendedores")
    @PreAuthorize("hasRole('SUPERVISOR')")
    public ResponseEntity<List<UsuarioResponse>> listarMisVendedores(
            Authentication authentication
    ) {
        Usuario actual = usuarioActual(authentication);

        if (actual.getRol() != RolUsuario.SUPERVISOR) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        return ResponseEntity.ok(
                usuarioService.listarVendedoresDeSupervisor(
                        actual.getId()
                )
        );
    }

    private boolean esAdministrador(Authentication authentication) {
        return usuarioActual(authentication).getRol()
                == RolUsuario.ADMINISTRADOR;
    }

    private Usuario usuarioActual(Authentication authentication) {
        return usuarioRepository
                .findByNombreUsuario(authentication.getName())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Usuario autenticado no encontrado"
                ));
    }
}
