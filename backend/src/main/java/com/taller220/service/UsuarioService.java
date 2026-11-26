package com.taller220.service;

import com.taller220.domain.Rol;
import com.taller220.domain.Usuario;
import com.taller220.exception.ApiException;
import com.taller220.repository.UsuarioRepository;
import com.taller220.security.CurrentUserService;
import com.taller220.web.dto.UsuarioCreateRequest;
import com.taller220.web.dto.UsuarioDto;
import com.taller220.web.dto.UsuarioUpdateRequest;
import com.taller220.web.mapper.DtoMapper;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final CurrentUserService currentUserService;

    public UsuarioService(UsuarioRepository usuarioRepository,
                          PasswordEncoder passwordEncoder,
                          CurrentUserService currentUserService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.currentUserService = currentUserService;
    }

    @Transactional(readOnly = true)
    public List<UsuarioDto> listar() {
        return usuarioRepository.findAll(Sort.by(Sort.Direction.ASC, "nombre")).stream()
                .map(DtoMapper::usuario).toList();
    }

    @Transactional(readOnly = true)
    public List<UsuarioDto> tecnicos() {
        return usuarioRepository.findByRolOrderByNombreAsc(Rol.TECNICO).stream()
                .filter(Usuario::isActivo)
                .map(DtoMapper::usuario).toList();
    }

    @Transactional(readOnly = true)
    public UsuarioDto obtener(Long id) {
        return DtoMapper.usuario(buscar(id));
    }

    @Transactional
    public UsuarioDto crear(UsuarioCreateRequest request) {
        String email = request.email().trim().toLowerCase();
        if (usuarioRepository.existsByEmailIgnoreCase(email)) {
            throw ApiException.conflict("Ya existe un usuario con ese correo.");
        }
        Usuario usuario = new Usuario();
        usuario.setNombre(request.nombre().trim());
        usuario.setEmail(email);
        usuario.setPasswordHash(passwordEncoder.encode(request.password()));
        usuario.setTelefono(request.telefono());
        usuario.setRol(request.rol());
        usuario.setActivo(true);
        return DtoMapper.usuario(usuarioRepository.save(usuario));
    }

    @Transactional
    public UsuarioDto actualizar(Long id, UsuarioUpdateRequest request) {
        Usuario usuario = buscar(id);
        Usuario actual = currentUserService.require();
        if (usuario.getId().equals(actual.getId())) {
            if (!request.activo()) {
                throw ApiException.badRequest("No puedes desactivar tu propia cuenta.");
            }
            if (request.rol() != Rol.ADMIN) {
                throw ApiException.badRequest("No puedes quitarte el rol de administrador.");
            }
        }
        usuario.setNombre(request.nombre().trim());
        usuario.setTelefono(request.telefono());
        usuario.setRol(request.rol());
        usuario.setActivo(request.activo());
        return DtoMapper.usuario(usuarioRepository.save(usuario));
    }

    @Transactional(readOnly = true)
    public Usuario buscar(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Usuario no encontrado."));
    }
}
