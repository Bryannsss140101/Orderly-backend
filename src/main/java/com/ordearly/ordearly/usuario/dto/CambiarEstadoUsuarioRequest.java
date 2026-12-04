package com.ordearly.ordearly.usuario.dto;

import jakarta.validation.constraints.NotNull;

public record CambiarEstadoUsuarioRequest(@NotNull Boolean activo) {
}
