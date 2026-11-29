package com.huertohogar.backend.security;

import com.huertohogar.backend.usuarios.Rol;

// Es lo que el Integrante 3 recibe con @AuthenticationPrincipal.
public record UsuarioAutenticado(Long id, String email, Rol rol) {}