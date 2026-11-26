package com.taller220.service;

import com.taller220.domain.RefreshToken;
import com.taller220.domain.Rol;
import com.taller220.domain.Usuario;
import com.taller220.exception.ApiException;
import com.taller220.repository.RefreshTokenRepository;
import com.taller220.repository.UsuarioRepository;
import com.taller220.security.CurrentUserService;
import com.taller220.security.JwtService;
import com.taller220.web.dto.AuthResponse;
import com.taller220.web.dto.LoginRequest;
import com.taller220.web.dto.RefreshRequest;
import com.taller220.web.dto.RegisterRequest;
import com.taller220.web.dto.UsuarioDto;
import com.taller220.web.mapper.DtoMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final CurrentUserService currentUserService;
    private final long refreshDays;

    private final SecureRandom random = new SecureRandom();

    public AuthService(UsuarioRepository usuarioRepository,
                       RefreshTokenRepository refreshTokenRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService,
                       AuthenticationManager authenticationManager,
                       CurrentUserService currentUserService,
                       @Value("${app.jwt.refresh-days}") long refreshDays) {
        this.usuarioRepository = usuarioRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
        this.currentUserService = currentUserService;
        this.refreshDays = refreshDays;
    }

    @Transactional
    public AuthResponse registrar(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        if (usuarioRepository.existsByEmailIgnoreCase(email)) {
            throw ApiException.conflict("Ya existe una cuenta con ese correo.");
        }
        Usuario usuario = new Usuario();
        usuario.setNombre(request.nombre().trim());
        usuario.setEmail(email);
        usuario.setPasswordHash(passwordEncoder.encode(request.password()));
        usuario.setTelefono(request.telefono());
        usuario.setRol(Rol.CLIENTE);
        usuario.setActivo(true);
        usuarioRepository.save(usuario);
        return emitirTokens(usuario);
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        try {
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
                    request.email().trim().toLowerCase(), request.password()));
        } catch (AuthenticationException ex) {
            throw ApiException.unauthorized("Correo o contraseña incorrectos.");
        }
        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(request.email().trim())
                .orElseThrow(() -> ApiException.unauthorized("Correo o contraseña incorrectos."));
        if (!usuario.isActivo()) {
            throw ApiException.forbidden("Tu cuenta está desactivada. Contacta al taller.");
        }
        return emitirTokens(usuario);
    }

    @Transactional
    public AuthResponse refresh(RefreshRequest request) {
        String hash = sha256(request.refreshToken());
        RefreshToken token = refreshTokenRepository.findByTokenHash(hash)
                .orElseThrow(() -> ApiException.unauthorized("La sesión expiró. Inicia sesión nuevamente."));
        if (token.isRevocado() || token.getExpiraEn().isBefore(LocalDateTime.now())) {
            throw ApiException.unauthorized("La sesión expiró. Inicia sesión nuevamente.");
        }
        token.setRevocado(true);
        refreshTokenRepository.save(token);

        Usuario usuario = token.getUsuario();
        if (!usuario.isActivo()) {
            throw ApiException.forbidden("Tu cuenta está desactivada.");
        }
        return emitirTokens(usuario);
    }

    @Transactional
    public void logout(String refreshTokenRaw) {
        if (refreshTokenRaw == null || refreshTokenRaw.isBlank()) {
            return;
        }
        refreshTokenRepository.findByTokenHash(sha256(refreshTokenRaw)).ifPresent(token -> {
            token.setRevocado(true);
            refreshTokenRepository.save(token);
        });
    }

    @Transactional(readOnly = true)
    public UsuarioDto perfil() {
        return DtoMapper.usuario(currentUserService.require());
    }

    private AuthResponse emitirTokens(Usuario usuario) {
        String access = jwtService.generarAccessToken(usuario);
        String refresh = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(randomBytes(32));

        RefreshToken token = new RefreshToken();
        token.setUsuario(usuario);
        token.setTokenHash(sha256(refresh));
        token.setExpiraEn(LocalDateTime.now().plusDays(refreshDays));
        token.setRevocado(false);
        refreshTokenRepository.save(token);

        return new AuthResponse(access, refresh, jwtService.getAccessMinutes() * 60,
                DtoMapper.usuario(usuario));
    }

    private byte[] randomBytes(int length) {
        byte[] bytes = new byte[length];
        random.nextBytes(bytes);
        return bytes;
    }

    private String sha256(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 no disponible", ex);
        }
    }
}
