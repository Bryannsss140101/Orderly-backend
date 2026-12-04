package com.ordearly.ordearly.caja.dto;

import com.ordearly.ordearly.caja.domain.MetodoPagoCaja;
import com.ordearly.ordearly.caja.domain.Pago;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PagoResponse(Long id, Long pedidoId, MetodoPagoCaja metodoPago, BigDecimal monto,
        LocalDateTime fechaHora) {
    public static PagoResponse from(Pago pago) {
        return new PagoResponse(pago.getId(), pago.getPedido().getId(), pago.getMetodoPago(),
                pago.getMonto(), pago.getFechaHora());
    }
}
