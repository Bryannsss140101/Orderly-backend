package com.ordearly.ordearly.seguridad.dto;

import com.ordearly.ordearly.usuario.domain.Rol;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank @Size(max = 120) String nombre,
        @NotBlank @Size(max = 100) String username,
        @NotBlank @Size(min = 6, max = 100) String password,
        @NotNull Rol rol,
        @NotNull Long localId) {
}
