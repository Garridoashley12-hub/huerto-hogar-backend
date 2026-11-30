package com.huertohogar.backend.boletas.dto;

import com.huertohogar.backend.boletas.Boleta;
import com.huertohogar.backend.boletas.EstadoBoleta;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record BoletaResponse(
        Long id,
        Long usuarioId,
        String usuarioNombre,
        Instant fecha,
        BigDecimal total,
        EstadoBoleta estado,
        List<DetalleResponse> detalles
) {
    // Convierte la entidad en el DTO que sale por la API
    public static BoletaResponse de(Boleta b) {
        List<DetalleResponse> det = b.getDetalles().stream()
                .map(d -> new DetalleResponse(
                        d.getProducto().getId(),
                        d.getProducto().getCodigo(),
                        d.getProducto().getNombre(),
                        d.getCantidad(),
                        d.getPrecioUnitario(),
                        d.getSubtotal()))
                .toList();
        return new BoletaResponse(
                b.getId(),
                b.getUsuario().getId(),
                b.getUsuario().getNombre() + " " + b.getUsuario().getApellido(),
                b.getFechaCreacion(),
                b.getTotal(),
                b.getEstado(),
                det);
    }
}
