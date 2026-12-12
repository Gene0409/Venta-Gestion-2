
package com.ventagestion.backend.controller;

import com.ventagestion.backend.dto.venta.HistorialVentaFiltroRequest;
import com.ventagestion.backend.dto.venta.HistorialVentaResponse;
import com.ventagestion.backend.dto.venta.CambioVentaResponse;
import com.ventagestion.backend.entity.Usuario;
import com.ventagestion.backend.repository.UsuarioRepository;
import com.ventagestion.backend.service.HistorialVentaService;
import com.ventagestion.backend.service.CambioVentaService;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/historial")
@PreAuthorize("hasAnyRole('ADMINISTRADOR','SUPERVISOR','VENDEDOR','AUDITOR')")
public class HistorialVentaController {

    private final HistorialVentaService historialVentaService;
    private final UsuarioRepository usuarioRepository;
    private final CambioVentaService cambioVentaService;

    public HistorialVentaController(
            HistorialVentaService historialVentaService,
            UsuarioRepository usuarioRepository,
            CambioVentaService cambioVentaService
    ) {
        this.historialVentaService = historialVentaService;
        this.usuarioRepository = usuarioRepository;
        this.cambioVentaService = cambioVentaService;
    }

    @GetMapping("/movimientos")
    public ResponseEntity<List<CambioVentaResponse>> movimientos(Authentication authentication) {
        Usuario usuario = usuarioRepository.findByNombreUsuario(authentication.getName())
                .orElseThrow(() -> new IllegalArgumentException("Usuario autenticado no encontrado"));
        return ResponseEntity.ok(cambioVentaService.paraUsuario(usuario));
    }

    @GetMapping("/movimientos/venta/{ventaId}")
    public ResponseEntity<List<CambioVentaResponse>> movimientosVenta(
            @PathVariable Long ventaId, Authentication authentication) {
        Usuario usuario = usuarioRepository.findByNombreUsuario(authentication.getName())
                .orElseThrow(() -> new IllegalArgumentException("Usuario autenticado no encontrado"));
        return ResponseEntity.ok(cambioVentaService.porVenta(ventaId, usuario));
    }

    @GetMapping("/ventas")
    public ResponseEntity<HistorialVentaResponse> consultar(
            @ModelAttribute HistorialVentaFiltroRequest filtro,
            Authentication authentication
    ) {
        Usuario usuario = usuarioRepository
                .findByNombreUsuario(authentication.getName())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Usuario autenticado no encontrado"
                ));

        return ResponseEntity.ok(
                historialVentaService.obtenerHistorial(usuario, filtro)
        );
    }
}
