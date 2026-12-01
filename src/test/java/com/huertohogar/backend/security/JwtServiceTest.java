package com.huertohogar.backend.security;

import com.huertohogar.backend.usuarios.Rol;
import com.huertohogar.backend.usuarios.Usuario;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {
    private JwtService jwtService;
    private Usuario usuarioPrueba;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService("test-secret-de-al-menos-32-caracteres-para-hmac");
        usuarioPrueba = new Usuario();
        usuarioPrueba.setEmail("test@huertohogar.cl");
        usuarioPrueba.setRol(Rol.CLIENTE);
    }

    @Test
    void generaTokenValidoQueSePuedeLeer() {
        String token = jwtService.generarAccessToken(usuarioPrueba);
        assertNotNull(token);
        assertFalse(token.isBlank());

        var claims = jwtService.leer(token);
        assertTrue(claims.isPresent());
        assertEquals("test@huertohogar.cl", claims.get().getSubject());
        assertEquals("CLIENTE", claims.get().get("rol"));
    }

    @Test
    void tokenAlteradoNoSePuedeLeer() {
        String token = jwtService.generarAccessToken(usuarioPrueba);
        String tokenAlterado = token + "x";

        var claims = jwtService.leer(tokenAlterado);
        assertTrue(claims.isEmpty());
    }

    @Test
    void tokenConOtroSecretoNoSePuedeLeer() {
        String token = jwtService.generarAccessToken(usuarioPrueba);
        JwtService otroServicio = new JwtService("otro-secreto-de-al-menos-32-caracteres-para-hmac");

        var claims = otroServicio.leer(token);
        assertTrue(claims.isEmpty());
    }
}