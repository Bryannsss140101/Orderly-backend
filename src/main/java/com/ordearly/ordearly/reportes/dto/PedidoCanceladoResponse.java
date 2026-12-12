package com.ordearly.ordearly.reportes.dto;

import com.ordearly.ordearly.pedidos.domain.Pedido;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PedidoCanceladoResponse(Long pedidoId, String tipo, Integer mesaNumero, String mozoUsername,
        BigDecimal total, String observaciones, LocalDateTime creadoEn, LocalDateTime canceladoEn) {
    public static PedidoCanceladoResponse from(Pedido pedido) {
        return new PedidoCanceladoResponse(pedido.getId(), pedido.getTipo().name(),
                pedido.getMesa() == null ? null : pedido.getMesa().getNumero(), pedido.getMozoUsername(),
                pedido.getTotal(), pedido.getObservaciones(), pedido.getCreadoEn(), pedido.getActualizadoEn());
    }
}
