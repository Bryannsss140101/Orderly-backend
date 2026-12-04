package com.ordearly.ordearly.reportes.dto;

import java.math.BigDecimal;

public record VentasMozoResponse(String mozoUsername, Long pedidosAtendidos, BigDecimal totalVendido) {
}
