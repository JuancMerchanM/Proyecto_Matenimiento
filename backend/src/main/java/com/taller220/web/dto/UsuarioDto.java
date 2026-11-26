package com.taller220.web.dto;

import com.taller220.domain.Rol;

import java.time.LocalDateTime;

public record UsuarioDto(
        Long id,
        String nombre,
        String email,
        String telefono,
        Rol rol,
        boolean activo,
        LocalDateTime creadoEn
) {
}
