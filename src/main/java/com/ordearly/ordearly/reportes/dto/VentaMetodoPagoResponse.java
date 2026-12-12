package com.ordearly.ordearly.reportes.dto;

import com.ordearly.ordearly.caja.domain.MetodoPagoCaja;
import java.math.BigDecimal;

public record VentaMetodoPagoResponse(MetodoPagoCaja metodoPago, Long cantidadPedidos, BigDecimal total) {
}
