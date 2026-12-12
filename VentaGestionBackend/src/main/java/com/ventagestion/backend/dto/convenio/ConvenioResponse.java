
package com.ventagestion.backend.dto.convenio;

import com.ventagestion.backend.entity.Convenio;

public record ConvenioResponse(
        String id,
        String nombre,
        String categoria,
        String descripcion,
        Double porcentajeComision,
        Boolean activo
) {
    public static ConvenioResponse desdeEntidad(Convenio convenio) {
        return new ConvenioResponse(
                convenio.getId(),
                convenio.getNombre(),
                convenio.getCategoria(),
                convenio.getDescripcion(),
                convenio.getPorcentajeComision(),
                convenio.getActivo()
        );
    }
}
