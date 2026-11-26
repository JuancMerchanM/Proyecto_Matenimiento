package com.taller220.web.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record AsignacionRequest(
        @NotNull(message = "Selecciona un técnico") Long tecnicoId,
        LocalDate fechaPromesa
) {
}
