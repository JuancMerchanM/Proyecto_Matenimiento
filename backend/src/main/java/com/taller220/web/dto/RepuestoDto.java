package com.taller220.web.dto;

import java.math.BigDecimal;

public record RepuestoDto(
        Long id,
        String sku,
        String nombre,
        String categoria,
        int stock,
        int stockMinimo,
        BigDecimal precio,
        boolean activo,
        boolean stockBajo
) {
}
