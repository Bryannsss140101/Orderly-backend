package com.ordearly.ordearly.reportes.dto;

import java.math.BigDecimal;

public record TopProductoResponse(Long productoId, String nombre, String area, Long unidadesVendidas,
        BigDecimal totalGenerado) {
}
