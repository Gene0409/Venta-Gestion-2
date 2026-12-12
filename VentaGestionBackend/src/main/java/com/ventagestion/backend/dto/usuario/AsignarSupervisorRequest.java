
package com.ventagestion.backend.dto.usuario;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class AsignarSupervisorRequest {

    @NotNull(message = "El identificador del supervisor es obligatorio")
    @Positive(message = "El identificador del supervisor debe ser positivo")
    private Long supervisorId;

    public AsignarSupervisorRequest() {
    }

    public Long getSupervisorId() {
        return supervisorId;
    }

    public void setSupervisorId(Long supervisorId) {
        this.supervisorId = supervisorId;
    }
}
