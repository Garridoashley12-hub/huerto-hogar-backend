package com.huertohogar.backend.boletas.dto;

import java.math.BigDecimal;

public record DetalleResponse(
        Long productoId,
        String codigoProducto,
        String nombreProducto,
        Integer cantidad,
        BigDecimal precioUnitario,
        BigDecimal subtotal
) {}
