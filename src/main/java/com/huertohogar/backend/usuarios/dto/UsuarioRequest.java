package com.huertohogar.backend.usuarios.dto;

import com.huertohogar.backend.usuarios.Rol;
import jakarta.validation.constraints.*;

// Al crear, password es obligatoria. Al actualizar, si va vacía se conserva la anterior.
public record UsuarioRequest(
        @NotBlank @Pattern(regexp = "^[0-9]{7,8}[0-9Kk]$", message = "RUN sin puntos ni guion, ej: 19011022K") String rut,
        @NotBlank @Size(min = 3, max = 80) String nombre,
        @NotBlank @Size(min = 3, max = 80) String apellido,
        @NotBlank @Email @Size(max = 120) String email,
        @Size(min = 4, max = 10) String password,
        @NotNull Rol rol,
        @Size(max = 200) String direccion,
        @Size(max = 80) String comuna
) {}
