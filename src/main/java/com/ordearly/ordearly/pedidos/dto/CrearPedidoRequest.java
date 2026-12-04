package com.ordearly.ordearly.pedidos.dto;

import com.ordearly.ordearly.pedidos.domain.TipoPedido;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

public record CrearPedidoRequest(
        @NotNull(message = "El tipo de pedido es obligatorio") TipoPedido tipo,
        Long mesaId,
        @Size(max = 120) String clienteNombre,
        @Size(max = 300) String observaciones,
        @NotEmpty(message = "El pedido debe contener al menos un producto") @Valid List<ItemPedidoRequest> items) {
}
