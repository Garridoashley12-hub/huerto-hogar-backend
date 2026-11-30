package com.huertohogar.backend.auth.dto;

public record AuthResponse(String accessToken, String refreshToken, UsuarioResponse usuario) {}