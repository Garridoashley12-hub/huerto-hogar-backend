package com.huertohogar.backend.auth;

import com.huertohogar.backend.auth.dto.AuthResponse;
import com.huertohogar.backend.auth.dto.RegistroRequest;
import com.huertohogar.backend.auth.dto.UsuarioResponse;
import com.huertohogar.backend.common.ReglaNegocioException;
import com.huertohogar.backend.security.JwtService;
import com.huertohogar.backend.security.RefreshToken;
import com.huertohogar.backend.security.RefreshTokenRepository;
import com.huertohogar.backend.usuarios.Rol;
import com.huertohogar.backend.usuarios.Usuario;
import com.huertohogar.backend.usuarios.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.time.Instant;
import java.util.HexFormat;
import java.util.UUID;

@Service
public class AuthService {
    private static final Duration REFRESH_TTL = Duration.ofDays(7);
    private final UsuarioRepository usuarioRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UsuarioRepository usuarioRepository, RefreshTokenRepository refreshTokenRepository,
                       PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public UsuarioResponse registrar(RegistroRequest req) {
        if (usuarioRepository.existsByEmail(req.email())) {
            throw new ReglaNegocioException("El email ya está registrado");
        }
        if (usuarioRepository.existsByRut(req.rut())) {
            throw new ReglaNegocioException("El RUT ya está registrado");
        }
        Usuario u = new Usuario();
        u.setRut(req.rut());
        u.setNombre(req.nombre().trim());
        u.setApellido(req.apellido().trim());
        u.setEmail(req.email().trim().toLowerCase());
        u.setPasswordHash(passwordEncoder.encode(req.password()));
        u.setRol(Rol.CLIENTE);            // el registro público SIEMPRE crea clientes
        u.setDireccion(req.direccion());
        u.setComuna(req.comuna());
        return UsuarioResponse.de(usuarioRepository.save(u));
    }

    @Transactional
    public AuthResponse login(String email, String password) {
        Usuario u = usuarioRepository.findByEmail(email.trim().toLowerCase())
                .filter(Usuario::isActivo)
                .filter(x -> passwordEncoder.matches(password, x.getPasswordHash()))
                .orElseThrow(CredencialesInvalidasException::new);
        return emitir(u);
    }

    // Rotación: el refresh usado se revoca y se entrega uno nuevo.
    @Transactional
    public AuthResponse refrescar(String refreshPlano) {
        RefreshToken actual = refreshTokenRepository.findByTokenHash(sha256(refreshPlano))
                .orElseThrow(CredencialesInvalidasException::new);
        if (actual.isRevocado()) {
            // Alguien reutilizó un refresh ya usado: posible robo. Se cierran TODAS las sesiones del usuario.
            refreshTokenRepository.findByUsuarioId(actual.getUsuario().getId())
                    .forEach(RefreshToken::revocar);
            throw new CredencialesInvalidasException();
        }
        if (actual.getExpiraEn().isBefore(Instant.now())) {
            throw new CredencialesInvalidasException();
        }
        actual.revocar();
        return emitir(actual.getUsuario());
    }

    @Transactional
    public void cerrarSesion(String refreshPlano) {
        refreshTokenRepository.findByTokenHash(sha256(refreshPlano)).ifPresent(RefreshToken::revocar);
    }

    @Transactional(readOnly = true)
    public UsuarioResponse obtenerPorId(Long id) {
        return usuarioRepository.findById(id).map(UsuarioResponse::de)
                .orElseThrow(CredencialesInvalidasException::new);
    }

    private AuthResponse emitir(Usuario u) {
        String access = jwtService.generarAccessToken(u);
        String refreshPlano = UUID.randomUUID() + UUID.randomUUID().toString().replace("-", "");
        refreshTokenRepository.save(new RefreshToken(u, sha256(refreshPlano), Instant.now().plus(REFRESH_TTL)));
        return new AuthResponse(access, refreshPlano, UsuarioResponse.de(u));
    }

    static String sha256(String texto) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(texto.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
