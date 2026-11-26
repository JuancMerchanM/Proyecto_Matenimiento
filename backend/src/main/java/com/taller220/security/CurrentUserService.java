package com.taller220.security;

import com.taller220.domain.Rol;
import com.taller220.domain.Usuario;
import com.taller220.exception.ApiException;
import com.taller220.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class CurrentUserService {

    private final UsuarioRepository usuarioRepository;

    public CurrentUserService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public Usuario require() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Debes iniciar sesión.");
        }
        return usuarioRepository.findByEmailIgnoreCase(auth.getName())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Sesión no válida."));
    }

    public boolean esAdmin() {
        return require().getRol() == Rol.ADMIN;
    }

    public boolean esTecnico() {
        return require().getRol() == Rol.TECNICO;
    }

    public boolean esCliente() {
        return require().getRol() == Rol.CLIENTE;
    }
}
