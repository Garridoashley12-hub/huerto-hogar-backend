package com.huertohogar.backend.usuarios.dto;

import com.huertohogar.backend.usuarios.Rol;
import jakarta.validation.constraints.*;

// En creación, password es obligatoria. En actualización, si viene vacía se conserva la anterior.
public record UsuarioRequest(
        @NotBlank @Pattern(regexp = "^\\d{1,2}\\.\\d{3}\\.\\d{3}-[\\dkK]$", message = "RUT con formato 12.345.678-9") String rut,
        @NotBlank @Size(min = 3, max = 80) String nombre,
        @NotBlank @Size(min = 3, max = 80) String apellido,
        @NotBlank @Email @Size(max = 120) String email,
        @Size(min = 6, max = 50) String password,
        @NotNull Rol rol,
        @Size(max = 200) String direccion,
        @Size(max = 80) String comuna
) {}