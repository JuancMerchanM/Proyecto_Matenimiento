package com.taller220.web.dto;

import com.taller220.domain.TipoCita;

import java.time.LocalDateTime;

public record CitaDto(
        Long id,
        Long ordenId,
        String codigoOrden,
        Long tecnicoId,
        String tecnicoNombre,
        LocalDateTime fechaHora,
        TipoCita tipo,
        String notas
) {
}
