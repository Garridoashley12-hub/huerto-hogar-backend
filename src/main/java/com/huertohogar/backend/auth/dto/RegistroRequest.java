package com.huertohogar.backend.auth.dto;

import jakarta.validation.constraints.*;

public record RegistroRequest(
        @NotBlank @Pattern(regexp = "^[0-9]{7,8}[0-9Kk]$", message = "RUN sin puntos ni guion, ej: 19011022K") String rut,
        @NotBlank @Size(min = 3, max = 80) String nombre,
        @NotBlank @Size(min = 3, max = 80) String apellido,
        @NotBlank @Email @Size(max = 120) String email,
        @NotBlank @Size(min = 4, max = 10) String password,
        @NotBlank @Size(min = 5, max = 200) String direccion,
        @NotBlank @Size(min = 3, max = 80) String comuna
) {}
