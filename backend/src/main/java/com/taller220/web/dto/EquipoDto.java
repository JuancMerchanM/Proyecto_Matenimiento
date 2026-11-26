package com.taller220.web.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record EquipoDto(
        Long id,
        Long tipoEquipoId,
        String tipoEquipo,
        String icono,
        Long marcaId,
        String marca,
        String modelo,
        String numeroSerie,
        LocalDate fechaCompra,
        String fotoUrl,
        String notas,
        boolean activo,
        long ordenes,
        LocalDateTime creadoEn
) {
}
