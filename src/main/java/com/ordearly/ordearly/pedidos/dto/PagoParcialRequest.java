package com.ordearly.ordearly.pedidos.dto;

import com.ordearly.ordearly.caja.domain.MetodoPagoCaja;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record PagoParcialRequest(
        @NotNull(message = "El método de pago es obligatorio") MetodoPagoCaja metodoPago,
        @NotNull(message = "El monto del pago es obligatorio")
        @DecimalMin(value = "0.00", inclusive = false, message = "El monto debe ser mayor a cero")
        @Digits(integer = 8, fraction = 2, message = "El monto debe tener como máximo dos decimales") BigDecimal monto) {
}
