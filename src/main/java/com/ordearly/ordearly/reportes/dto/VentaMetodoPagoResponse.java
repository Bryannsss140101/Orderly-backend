package com.ordearly.ordearly.reportes.dto;

import com.ordearly.ordearly.pedidos.domain.MetodoPago;
import java.math.BigDecimal;

public record VentaMetodoPagoResponse(MetodoPago metodoPago, Long cantidadPedidos, BigDecimal total) {
}
