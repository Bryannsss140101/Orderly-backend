package com.ordearly.ordearly.pedidos.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record CerrarPedidoRequest(
        @NotEmpty(message = "Debe registrar al menos un pago") @Valid List<PagoParcialRequest> pagos) {
}
