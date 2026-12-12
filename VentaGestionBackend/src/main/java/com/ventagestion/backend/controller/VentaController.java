
package com.ventagestion.backend.controller;

import com.ventagestion.backend.dto.venta.VentaRequest;
import com.ventagestion.backend.dto.venta.VentaResponse;
import com.ventagestion.backend.entity.Usuario;
import com.ventagestion.backend.enums.RolUsuario;
import com.ventagestion.backend.repository.UsuarioRepository;
import com.ventagestion.backend.service.VentaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ventas")
public class VentaController {

    private final VentaService ventaService;
    private final UsuarioRepository usuarioRepository;

    public VentaController(
            VentaService ventaService,
            UsuarioRepository usuarioRepository
    ) {
        this.ventaService = ventaService;
        this.usuarioRepository = usuarioRepository;
    }

    @PostMapping
    @PreAuthorize("hasRole('VENDEDOR')")
    public ResponseEntity<VentaResponse> registrar(
            @Valid @RequestBody VentaRequest request,
            Authentication authentication
    ) {
        Usuario actual = usuarioActual(authentication);

        if (actual.getRol() != RolUsuario.VENDEDOR) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ventaService.registrarVenta(
                        actual.getId(),
                        request
                ));
    }

    @PutMapping("/{ventaId}")
    @PreAuthorize("hasRole('VENDEDOR')")
    public ResponseEntity<VentaResponse> actualizar(
            @PathVariable Long ventaId,
            @Valid @RequestBody VentaRequest request,
            Authentication authentication
    ) {
        Usuario actual = usuarioActual(authentication);
        return ResponseEntity.ok(ventaService.actualizarVenta(ventaId, actual.getId(), request));
    }

    @GetMapping("/mis-ventas")
    @PreAuthorize("hasRole('VENDEDOR')")
    public ResponseEntity<List<VentaResponse>> misVentas(
            Authentication authentication
    ) {
        Usuario actual = usuarioActual(authentication);

        if (actual.getRol() != RolUsuario.VENDEDOR) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        return ResponseEntity.ok(
                ventaService.listarVentasDeVendedor(actual.getId())
        );
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<List<VentaResponse>> listarTodas(
            Authentication authentication
    ) {
        Usuario actual = usuarioActual(authentication);

        if (actual.getRol() != RolUsuario.ADMINISTRADOR) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        return ResponseEntity.ok(ventaService.listarTodasLasVentas());
    }

    @GetMapping("/{ventaId}")
    public ResponseEntity<VentaResponse> obtener(
            @PathVariable Long ventaId,
            Authentication authentication
    ) {
        Usuario actual = usuarioActual(authentication);

        VentaResponse venta = ventaService.obtenerVenta(ventaId);

        boolean administrador =
                actual.getRol() == RolUsuario.ADMINISTRADOR;

        boolean vendedorPropietario =
                actual.getRol() == RolUsuario.VENDEDOR
                        && venta.getVendedorId().equals(actual.getId());

        boolean supervisorAsignado =
                actual.getRol() == RolUsuario.SUPERVISOR
                        && venta.getSupervisorId() != null
                        && venta.getSupervisorId().equals(actual.getId());

        if (!administrador && !vendedorPropietario && !supervisorAsignado) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        return ResponseEntity.ok(venta);
    }

    @DeleteMapping("/{ventaId}")
    @PreAuthorize("hasRole('VENDEDOR')")
    public ResponseEntity<Void> eliminarBorrador(@PathVariable Long ventaId, Authentication authentication) {
        Usuario actual = usuarioActual(authentication);
        ventaService.eliminarBorrador(ventaId, actual.getId());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{ventaId}/enviar")
    @PreAuthorize("hasRole('VENDEDOR')")
    public ResponseEntity<VentaResponse> enviarRevision(
            @PathVariable Long ventaId,
            Authentication authentication
    ) {
        Usuario actual = usuarioActual(authentication);

        if (actual.getRol() != RolUsuario.VENDEDOR) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        return ResponseEntity.ok(
                ventaService.enviarRevision(
                        ventaId,
                        actual.getId()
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
