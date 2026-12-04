package com.ordearly.ordearly.mesa.dto;

import com.ordearly.ordearly.mesa.domain.EstadoMesa;
import jakarta.validation.constraints.NotNull;

public record CambiarEstadoMesaRequest(
        @NotNull(message = "El estado es obligatorio") EstadoMesa estado) {
}
