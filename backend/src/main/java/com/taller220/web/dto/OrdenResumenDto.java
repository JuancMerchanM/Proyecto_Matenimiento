package com.taller220.web.dto;

import com.taller220.domain.EstadoOrden;
import com.taller220.domain.Prioridad;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record OrdenResumenDto(
        Long id,
        String codigo,
        EstadoOrden estado,
        Prioridad prioridad,
        String clienteNombre,
        String tecnicoNombre,
        String equipo,
        String fallaReportada,
        LocalDateTime fechaRecepcion,
        LocalDate fechaPromesa,
        BigDecimal total,
        BigDecimal saldo
) {
}
