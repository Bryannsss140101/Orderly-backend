package com.ordearly.ordearly.pedidos.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record AgregarItemsRequest(
        @NotEmpty(message = "Debe enviar al menos un ítem") @Valid List<ItemPedidoRequest> items) {
}
