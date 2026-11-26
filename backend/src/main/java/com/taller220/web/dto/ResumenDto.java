package com.taller220.web.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record ResumenDto(
        long ordenesAbiertas,
        long ordenesMes,
        long clientes,
        long tecnicos,
        BigDecimal ingresosMes,
        Double tiempoMedioHoras,
        Double satisfaccion,
        long calificaciones,
        Map<String, Long> porEstado,
        List<RepuestoDto> stockBajo,
        List<OrdenResumenDto> recientes
) {
}
