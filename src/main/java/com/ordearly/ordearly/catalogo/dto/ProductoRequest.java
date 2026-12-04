package com.ordearly.ordearly.catalogo.dto;

import com.ordearly.ordearly.catalogo.domain.AreaProducto;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;

public record ProductoRequest(
                @NotBlank String nombre,
                @NotBlank String categoria,
                @NotNull AreaProducto area,
                @NotNull @DecimalMin(value = "0.0", inclusive = false) BigDecimal precioVenta,
                @NotNull @DecimalMin("0.0") BigDecimal cargoEnvase,
                @PositiveOrZero Integer stock) {
}
