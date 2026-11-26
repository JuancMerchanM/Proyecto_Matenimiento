package com.taller220.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record EquipoRequest(
        @NotNull(message = "Selecciona el tipo de equipo") Long tipoEquipoId,
        @NotNull(message = "Selecciona la marca") Long marcaId,
        @NotBlank(message = "El modelo es obligatorio") @Size(max = 120) String modelo,
        @NotBlank(message = "El número de serie es obligatorio") @Size(max = 80) String numeroSerie,
        LocalDate fechaCompra,
        @Size(max = 500) String fotoUrl,
        @Size(max = 500) String notas
) {
}
