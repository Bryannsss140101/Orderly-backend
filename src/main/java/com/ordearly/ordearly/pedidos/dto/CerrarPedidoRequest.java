package com.ordearly.ordearly.pedidos.dto;

import com.ordearly.ordearly.pedidos.domain.MetodoPago;
import jakarta.validation.constraints.NotNull;

public record CerrarPedidoRequest(
        @NotNull(message = "El método de pago es obligatorio") MetodoPago metodoPago) {
}
