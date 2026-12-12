
package com.ventagestion.backend.controller;

import com.ventagestion.backend.dto.convenio.ConvenioRequest;
import com.ventagestion.backend.dto.convenio.ConvenioResponse;
import com.ventagestion.backend.service.ConvenioService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/convenios")
@Validated
public class ConvenioController {

    private final ConvenioService convenioService;

    public ConvenioController(ConvenioService convenioService) {
        this.convenioService = convenioService;
    }

    @GetMapping
    public ResponseEntity<List<ConvenioResponse>> listarActivos() {
        return ResponseEntity.ok(convenioService.listarActivos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ConvenioResponse> obtener(
            @PathVariable
            @NotBlank(message = "El identificador es obligatorio")
            String id
    ) {
        return ResponseEntity.ok(convenioService.obtenerPorId(id));
    }

    @GetMapping("/buscar")
    public ResponseEntity<List<ConvenioResponse>> buscar(
            @RequestParam
            @NotBlank(message = "El nombre de búsqueda es obligatorio")
            @Size(max = 150, message = "La búsqueda no puede superar 150 caracteres")
            String nombre
    ) {
        return ResponseEntity.ok(
                convenioService.buscarPorNombre(nombre)
        );
    }

    @GetMapping("/categoria/{categoria}")
    public ResponseEntity<List<ConvenioResponse>> porCategoria(
            @PathVariable
            @NotBlank(message = "La categoría es obligatoria")
            String categoria
    ) {
        return ResponseEntity.ok(
                convenioService.listarPorCategoria(categoria)
        );
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<ConvenioResponse> crear(
            @Valid @RequestBody ConvenioRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(convenioService.crear(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<ConvenioResponse> actualizar(
            @PathVariable String id,
            @Valid @RequestBody ConvenioRequest request
    ) {
        return ResponseEntity.ok(
                convenioService.actualizar(id, request)
        );
    }

    @PatchMapping("/{id}/desactivar")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<Void> desactivar(
            @PathVariable String id
    ) {
        convenioService.desactivar(id);
        return ResponseEntity.noContent().build();
    }
}
