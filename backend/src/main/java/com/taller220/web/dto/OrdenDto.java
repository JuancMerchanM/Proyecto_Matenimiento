package com.taller220.web.dto;

import com.taller220.domain.EstadoOrden;
import com.taller220.domain.Prioridad;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record OrdenDto(
        Long id,
        String codigo,
        EstadoOrden estado,
        Prioridad prioridad,
        String fallaReportada,
        String diagnostico,
        String observaciones,
        LocalDateTime fechaRecepcion,
        LocalDate fechaPromesa,
        LocalDateTime fechaEntrega,
        BigDecimal manoObra,
        BigDecimal total,
        BigDecimal pagado,
        BigDecimal saldo,
        int garantiaDias,
        LocalDate garantiaHasta,
        UsuarioDto cliente,
        UsuarioDto tecnico,
        EquipoDto equipo,
        List<DetalleDto> detalles,
        List<PagoDto> pagos,
        List<HistorialDto> historial,
        CalificacionDto calificacion,
        List<CitaDto> citas,
        LocalDateTime creadoEn
) {
}
