package com.taller220.web.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record RepuestoRequest(
        @NotBlank @Size(max = 40) String sku,
        @NotBlank @Size(max = 160) String nombre,
        @Size(max = 80) String categoria,
        @NotNull @Min(0) Integer stock,
        @NotNull @Min(0) Integer stockMinimo,
        @NotNull @DecimalMin("0.0") BigDecimal precio
) {
}
