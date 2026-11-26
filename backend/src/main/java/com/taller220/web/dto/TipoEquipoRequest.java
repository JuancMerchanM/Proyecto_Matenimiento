package com.taller220.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TipoEquipoRequest(
        @NotBlank @Size(max = 80) String nombre,
        @Size(max = 40) String icono
) {
}
