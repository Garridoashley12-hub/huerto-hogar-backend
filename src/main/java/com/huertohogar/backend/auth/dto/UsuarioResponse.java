package com.huertohogar.backend.auth.dto;

import com.huertohogar.backend.usuarios.Rol;
import com.huertohogar.backend.usuarios.Usuario;

public record UsuarioResponse(Long id, String rut, String nombre, String apellido,
                              String email, Rol rol, String direccion, String comuna, boolean activo) {
    public static UsuarioResponse de(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getRut(), u.getNombre(), u.getApellido(),
                u.getEmail(), u.getRol(), u.getDireccion(), u.getComuna(), u.isActivo());
    }
}