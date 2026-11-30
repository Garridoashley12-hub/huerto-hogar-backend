package com.huertohogar.backend.auth.dto;

import jakarta.validation.constraints.*;

public record RegistroRequest(
        @NotBlank @Pattern(regexp = "^\\d{1,2}\\.\\d{3}\\.\\d{3}-[\\dkK]$", message = "RUT con formato 12.345.678-9") String rut,
        @NotBlank @Size(min = 3, max = 80) String nombre,
        @NotBlank @Size(min = 3, max = 80) String apellido,
        @NotBlank @Email @Size(max = 120) String email,
        @NotBlank @Size(min = 6, max = 50) String password,
        @NotBlank @Size(min = 5, max = 200) String direccion,
        @NotBlank @Size(min = 3, max = 80) String comuna
) {}