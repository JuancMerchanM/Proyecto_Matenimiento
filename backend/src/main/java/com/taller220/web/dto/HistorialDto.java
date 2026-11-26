package com.taller220.web.dto;

import com.taller220.domain.EstadoOrden;

import java.time.LocalDateTime;

public record HistorialDto(
        Long id,
        EstadoOrden estadoAnterior,
        EstadoOrden estadoNuevo,
        String comentario,
        String usuario,
        LocalDateTime fecha
) {
}
