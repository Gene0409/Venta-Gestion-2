
package com.ventagestion.backend.controller;

import com.ventagestion.backend.dto.venta.EstadoVentaResponse;
import com.ventagestion.backend.dto.venta.RevisionVentaRequest;
import com.ventagestion.backend.dto.venta.VentaResponse;
import com.ventagestion.backend.entity.Usuario;
import com.ventagestion.backend.enums.RolUsuario;
import com.ventagestion.backend.repository.UsuarioRepository;
import com.ventagestion.backend.service.RevisionVentaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/revisiones")
@PreAuthorize("hasRole('SUPERVISOR')")
public class RevisionVentaController {

    private final RevisionVentaService revisionVentaService;
    private final UsuarioRepository usuarioRepository;

    public RevisionVentaController(
            RevisionVentaService revisionVentaService,
            UsuarioRepository usuarioRepository
    ) {
        this.revisionVentaService = revisionVentaService;
        this.usuarioRepository = usuarioRepository;
    }

    @GetMapping("/pendientes")
    public ResponseEntity<List<VentaResponse>> listarPendientes(
            Authentication authentication
    ) {
        Usuario actual = usuarioActual(authentication);

        if (actual.getRol() != RolUsuario.SUPERVISOR) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        return ResponseEntity.ok(revisionVentaService.listarPendientes(actual.getId()));
    }

    @GetMapping("/ventas")
    public ResponseEntity<List<VentaResponse>> listarVentasAsignadas(Authentication authentication) {
        Usuario actual = usuarioActual(authentication);
        return ResponseEntity.ok(revisionVentaService.listarVentasAsignadas(actual.getId()));
    }

    @PostMapping("/{ventaId}")
    public ResponseEntity<EstadoVentaResponse> revisar(
            @PathVariable Long ventaId,
            @Valid @RequestBody RevisionVentaRequest request,
            Authentication authentication
    ) {
        Usuario actual = usuarioActual(authentication);

        if (actual.getRol() != RolUsuario.SUPERVISOR) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        return ResponseEntity.ok(
                revisionVentaService.revisarVenta(
                        actual.getId(),
                        ventaId,
                        request
                )
        );
    }

    private Usuario usuarioActual(Authentication authentication) {
        return usuarioRepository
                .findByNombreUsuario(authentication.getName())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Usuario autenticado no encontrado"
                ));
    }
}
