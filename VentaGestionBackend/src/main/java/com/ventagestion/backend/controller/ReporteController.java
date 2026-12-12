
package com.ventagestion.backend.controller;

import com.ventagestion.backend.entity.Usuario;
import com.ventagestion.backend.enums.RolUsuario;
import com.ventagestion.backend.repository.UsuarioRepository;
import com.ventagestion.backend.service.ReporteService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/reportes")
public class ReporteController {

    private final ReporteService reporteService;
    private final UsuarioRepository usuarioRepository;

    public ReporteController(
            ReporteService reporteService,
            UsuarioRepository usuarioRepository
    ) {
        this.reporteService = reporteService;
        this.usuarioRepository = usuarioRepository;
    }

    @GetMapping("/general")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','AUDITOR')")
    public ResponseEntity<Map<String, Object>> resumenGeneral(
            Authentication authentication
    ) {
        Usuario actual = usuarioActual(authentication);

        if (actual.getRol() != RolUsuario.ADMINISTRADOR &&
                actual.getRol() != RolUsuario.AUDITOR) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        return ResponseEntity.ok(
                reporteService.obtenerResumenGeneral()
        );
    }

    @GetMapping("/mis-ventas")
    @PreAuthorize("hasRole('VENDEDOR')")
    public ResponseEntity<Map<String, Object>> resumenPersonal(
            Authentication authentication
    ) {
        Usuario actual = usuarioActual(authentication);

        if (actual.getRol() != RolUsuario.VENDEDOR) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        return ResponseEntity.ok(
                reporteService.obtenerResumenVendedor(actual.getId())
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
