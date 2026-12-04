package com.ordearly.ordearly.catalogo.dto;

import jakarta.validation.constraints.NotNull;

public record AjustarStockRequest(@NotNull Integer cantidad) {
}
