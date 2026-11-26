package com.taller220.web.dto;

import java.math.BigDecimal;

public record DetalleDto(
        Long id,
        Long repuestoId,
        String sku,
        String nombre,
        int cantidad,
        BigDecimal precioUnitario,
        BigDecimal subtotal
) {
}
