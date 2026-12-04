package com.ordearly.ordearly.caja.dto;

import com.ordearly.ordearly.caja.domain.MetodoGastoCaja;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record RegistrarGastoRequest(
        @NotBlank @Size(max = 200) String concepto,
        @NotNull @DecimalMin("0.01") BigDecimal monto,
        @NotNull MetodoGastoCaja metodoPago) {
}
