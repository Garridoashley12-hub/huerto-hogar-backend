package com.huertohogar.backend.boletas.dto;

import com.huertohogar.backend.boletas.EstadoBoleta;
import jakarta.validation.constraints.NotNull;

public record EstadoRequest(@NotNull EstadoBoleta estado) {}
