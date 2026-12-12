package com.ventagestion.backend.controller;

import com.ventagestion.backend.dto.archivo.ArchivoResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@RestController
@RequestMapping("/api/archivos")
public class ArchivoController {
    private final Path directorio;

    public ArchivoController(@Value("${app.archivos.directorio:uploads/comprobantes}") String ruta) {
        this.directorio = Paths.get(ruta).toAbsolutePath().normalize();
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('VENDEDOR','ADMINISTRADOR')")
    public ResponseEntity<ArchivoResponse> subir(@RequestPart("archivo") MultipartFile archivo) throws Exception {
        if (archivo.isEmpty()) throw new IllegalArgumentException("El archivo está vacío");
        if (archivo.getSize() > 8L * 1024L * 1024L) throw new IllegalArgumentException("El archivo supera 8 MB");
        String tipo = archivo.getContentType() == null ? "" : archivo.getContentType().toLowerCase();
        if (!tipo.equals("image/jpeg") && !tipo.equals("image/png") && !tipo.equals("image/webp")) {
            throw new IllegalArgumentException("Solo se permiten imágenes JPG, PNG o WEBP");
        }
        String extension = switch (tipo) {
            case "image/png" -> ".png";
            case "image/webp" -> ".webp";
            default -> ".jpg";
        };
        Files.createDirectories(directorio);
        String nombre = UUID.randomUUID() + extension;
        Path destino = directorio.resolve(nombre).normalize();
        if (!destino.startsWith(directorio)) throw new IllegalArgumentException("Nombre de archivo no válido");
        archivo.transferTo(destino);
        return ResponseEntity.ok(new ArchivoResponse(nombre, "/api/archivos/" + nombre));
    }

    // Los nombres son UUID generados por el servidor; la URL se guarda en la venta.
    @GetMapping("/{nombre:.+}")
    public ResponseEntity<Resource> descargar(@PathVariable String nombre) throws Exception {
        if (nombre.contains("/") || nombre.contains("\\") || nombre.contains("..")) {
            return ResponseEntity.badRequest().build();
        }
        Path archivo = directorio.resolve(nombre).normalize();
        if (!archivo.startsWith(directorio) || !Files.exists(archivo)) return ResponseEntity.notFound().build();
        Resource recurso = new UrlResource(archivo.toUri());
        String tipo = Files.probeContentType(archivo);
        MediaType media = tipo == null ? MediaType.APPLICATION_OCTET_STREAM : MediaType.parseMediaType(tipo);
        return ResponseEntity.ok().contentType(media)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + nombre + "\"")
                .body(recurso);
    }
}
