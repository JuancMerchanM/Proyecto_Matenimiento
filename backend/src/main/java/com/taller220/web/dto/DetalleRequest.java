package com.taller220.web.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record DetalleRequest(
        @NotNull(message = "Selecciona el repuesto") Long repuestoId,
        @Min(value = 1, message = "La cantidad debe ser al menos 1") int cantidad
) {
}
