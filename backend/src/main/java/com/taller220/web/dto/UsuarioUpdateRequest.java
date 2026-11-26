package com.taller220.web.dto;

import com.taller220.domain.Rol;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UsuarioUpdateRequest(
        @NotBlank @Size(max = 120) String nombre,
        @Size(max = 30) String telefono,
        @NotNull Rol rol,
        boolean activo
) {
}
