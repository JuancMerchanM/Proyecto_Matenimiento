package com.taller220.web.dto;

import java.time.LocalDateTime;

public record CalificacionDto(
        Long id,
        int puntuacion,
        String comentario,
        LocalDateTime fecha
) {
}
