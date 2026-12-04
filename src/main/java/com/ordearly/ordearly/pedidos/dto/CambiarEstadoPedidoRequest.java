package com.ordearly.ordearly.pedidos.dto;

import com.ordearly.ordearly.pedidos.domain.EstadoPedido;
import jakarta.validation.constraints.NotNull;

public record CambiarEstadoPedidoRequest(
        @NotNull(message = "El estado es obligatorio") EstadoPedido estado) {
}
