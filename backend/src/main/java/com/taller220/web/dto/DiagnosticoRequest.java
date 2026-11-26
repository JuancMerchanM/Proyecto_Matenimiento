package com.taller220.web.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record DiagnosticoRequest(
        @NotBlank(message = "El diagnóstico es obligatorio")
        @Size(max = 2000)
        String diagnostico,

        @NotNull(message = "Registra la mano de obra")
        @DecimalMin(value = "0.0", message = "La mano de obra no puede ser negativa")
        BigDecimal manoObra
) {
}
