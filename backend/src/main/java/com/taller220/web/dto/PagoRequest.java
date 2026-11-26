package com.taller220.web.dto;

import com.taller220.domain.MetodoPago;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record PagoRequest(
        @NotNull(message = "Registra el monto")
        @DecimalMin(value = "0.01", message = "El monto debe ser mayor que cero")
        BigDecimal monto,

        @NotNull(message = "Selecciona el método de pago")
        MetodoPago metodo,

        @Size(max = 120) String referencia
) {
}
