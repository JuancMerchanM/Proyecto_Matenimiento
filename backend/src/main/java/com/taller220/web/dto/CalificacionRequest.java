package com.taller220.web.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

public record CalificacionRequest(
        @Min(value = 1, message = "La calificación va de 1 a 5")
        @Max(value = 5, message = "La calificación va de 1 a 5")
        int puntuacion,

        @Size(max = 500) String comentario
) {
}
