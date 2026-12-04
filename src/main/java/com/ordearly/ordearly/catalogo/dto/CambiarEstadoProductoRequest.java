package com.ordearly.ordearly.catalogo.dto;

import jakarta.validation.constraints.NotNull;

public record CambiarEstadoProductoRequest(@NotNull Boolean disponible) {
}
