package com.taller220.web.dto;

import com.taller220.domain.MetodoPago;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PagoDto(
        Long id,
        BigDecimal monto,
        MetodoPago metodo,
        String referencia,
        LocalDateTime fecha,
        String registradoPor
) {
}
