package com.huertohogar.backend.catalogo.producto.dto;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
public record ProductoRequest(
        @NotBlank @Size(max = 20) String codigo,
        @NotBlank @Size(max = 120) String nombre,
        @Size(max = 500) String descripcion,
        @NotNull @DecimalMin(value = "1") BigDecimal precio,
        @Size(max = 40) String unidad,
        @NotNull @Min(0) Integer stock,
        @NotNull @Min(0) Integer stockCritico,
        @Size(max = 255) String imagenUrl,
        @NotNull Long categoriaId
) {}
