package com.ordearly.ordearly.pedidos.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record ItemPedidoRequest(
        @NotNull(message = "El productoId es obligatorio") Long productoId,
        @NotNull(message = "La cantidad es obligatoria")
        @Positive(message = "La cantidad debe ser mayor a cero") Integer cantidad,
        boolean paraLlevar,
        @Size(max = 200) String nota) {
}
