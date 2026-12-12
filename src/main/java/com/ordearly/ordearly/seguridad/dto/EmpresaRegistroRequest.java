package com.ordearly.ordearly.seguridad.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record EmpresaRegistroRequest(
        @NotBlank @Size(max = 120) String empresa,
        @NotBlank @Size(max = 120) String local,
        @NotBlank @Size(max = 120) String nombre,
        @NotBlank @Size(max = 100) String username,
        @NotBlank @Size(min = 10, max = 100) String password) {
}
