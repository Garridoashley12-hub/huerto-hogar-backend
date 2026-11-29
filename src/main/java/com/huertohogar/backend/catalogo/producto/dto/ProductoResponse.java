package com.huertohogar.backend.catalogo.producto.dto;
import java.math.BigDecimal;
public record ProductoResponse(
        Long id,
        String codigo,
        String nombre,
        String descripcion,
        BigDecimal precio,
        String unidad,
        Integer stock,
        Integer stockCritico,
        boolean alertaStock,
        String imagenUrl,
        Long categoriaId,
        String categoriaNombre
) {}
