package com.ordearly.ordearly.mesa.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record MesaRequest(
        @NotNull(message = "El número de mesa es obligatorio")
        @Positive(message = "El número de mesa debe ser mayor a cero") Integer numero,
        @NotNull(message = "La capacidad es obligatoria")
        @Positive(message = "La capacidad debe ser mayor a cero") Integer capacidad,
        @NotBlank(message = "La zona es obligatoria")
        @Size(max = 60, message = "La zona no puede superar 60 caracteres") String zona) {
}
