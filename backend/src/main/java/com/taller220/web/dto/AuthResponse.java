package com.taller220.web.dto;

public record AuthResponse(
        String accessToken,
        String refreshToken,
        long expiresInSeconds,
        UsuarioDto usuario
) {
}
