package com.taller220.web.dto;

import com.taller220.domain.EstadoOrden;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record TransicionRequest(
        @NotNull(message = "Selecciona el nuevo estado") EstadoOrden estado,
        @Size(max = 500) String comentario
) {
}
