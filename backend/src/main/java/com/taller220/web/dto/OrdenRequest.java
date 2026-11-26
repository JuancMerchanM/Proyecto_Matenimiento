package com.taller220.web.dto;

import com.taller220.domain.Prioridad;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record OrdenRequest(
        @NotNull(message = "Selecciona el equipo") Long equipoId,
        @NotBlank(message = "Cuéntanos qué falla presenta") @Size(max = 1000) String fallaReportada,
        @NotNull(message = "Selecciona la prioridad") Prioridad prioridad,
        LocalDate fechaPromesa,
        @Size(max = 1000) String observaciones
) {
}
