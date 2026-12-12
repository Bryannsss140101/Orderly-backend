package com.ordearly.ordearly.local.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LocalRequest(
        @NotBlank @Size(max = 120) String nombre,
        Boolean activo) {
}
