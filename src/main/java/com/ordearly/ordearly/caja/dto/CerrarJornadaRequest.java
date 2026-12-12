package com.ordearly.ordearly.caja.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record CerrarJornadaRequest(
        @NotNull @DecimalMin("0.00") BigDecimal montoContado) {
}
