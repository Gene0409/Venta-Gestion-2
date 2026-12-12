
package com.ventagestion.backend.service;

import com.ventagestion.backend.dto.convenio.ConvenioRequest;
import com.ventagestion.backend.dto.convenio.ConvenioResponse;
import com.ventagestion.backend.entity.Convenio;
import com.ventagestion.backend.exception.RecursoNoEncontradoException;
import com.ventagestion.backend.repository.ConvenioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ConvenioService {

    private final ConvenioRepository convenioRepository;

    public ConvenioService(ConvenioRepository convenioRepository) {
        this.convenioRepository = convenioRepository;
    }

    @Transactional(readOnly = true)
    public List<ConvenioResponse> listarActivos() {
        return convenioRepository.findByActivoTrue()
                .stream()
                .map(ConvenioResponse::desdeEntidad)
                .toList();
    }

    @Transactional(readOnly = true)
    public ConvenioResponse obtenerPorId(String id) {
        Convenio convenio = buscarEntidad(id);

        if (!Boolean.TRUE.equals(convenio.getActivo())) {
            throw new RecursoNoEncontradoException(
                    "El convenio no está disponible"
            );
        }

        return ConvenioResponse.desdeEntidad(convenio);
    }

    @Transactional
    public ConvenioResponse crear(ConvenioRequest request) {
        if (convenioRepository.existsById(request.getId())) {
            throw new IllegalArgumentException(
                    "Ya existe un convenio con ese identificador"
            );
        }

        Convenio convenio = new Convenio();
        copiarDatos(request, convenio);
        convenio.setActivo(true);

        return ConvenioResponse.desdeEntidad(
                convenioRepository.save(convenio)
        );
    }

    @Transactional
    public ConvenioResponse actualizar(
            String id,
            ConvenioRequest request
    ) {
        Convenio convenio = buscarEntidad(id);

        copiarDatos(request, convenio);

        if (request.getActivo() != null) {
            convenio.setActivo(request.getActivo());
        }

        return ConvenioResponse.desdeEntidad(
                convenioRepository.save(convenio)
        );
    }

    @Transactional
    public void desactivar(String id) {
        Convenio convenio = buscarEntidad(id);
        convenio.setActivo(false);
        convenioRepository.save(convenio);
    }

    @Transactional(readOnly = true)
    public List<ConvenioResponse> buscarPorNombre(String nombre) {
        return convenioRepository
                .findByNombreContainingIgnoreCase(nombre)
                .stream()
                .filter(c -> Boolean.TRUE.equals(c.getActivo()))
                .map(ConvenioResponse::desdeEntidad)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ConvenioResponse> listarPorCategoria(String categoria) {
        return convenioRepository
                .findByCategoriaIgnoreCase(categoria)
                .stream()
                .filter(c -> Boolean.TRUE.equals(c.getActivo()))
                .map(ConvenioResponse::desdeEntidad)
                .toList();
    }

    private Convenio buscarEntidad(String id) {
        return convenioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Convenio no encontrado: " + id
                ));
    }

    private void copiarDatos(
            ConvenioRequest request,
            Convenio convenio
    ) {
        convenio.setNombre(request.getNombre());
        convenio.setCategoria(request.getCategoria());
        convenio.setDescripcion(request.getDescripcion());
        convenio.setPorcentajeComision(
                request.getPorcentajeComision()
        );
    }
}
