package com.taller220.web.dto;

import com.taller220.domain.TipoCita;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record CitaRequest(
        @NotNull Long ordenId,
        @NotNull Long tecnicoId,
        @NotNull LocalDateTime fechaHora,
        @NotNull TipoCita tipo,
        @Size(max = 300) String notas
) {
}
