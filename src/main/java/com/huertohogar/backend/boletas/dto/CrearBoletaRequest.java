package com.huertohogar.backend.boletas.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

// Sólo productos y cantidades. NO hay campo de precio.
public record CrearBoletaRequest(
        @NotEmpty @Valid List<ItemBoletaRequest> items
) {}
