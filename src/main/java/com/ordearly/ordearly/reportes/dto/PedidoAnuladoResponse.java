package com.ordearly.ordearly.reportes.dto;

import com.ordearly.ordearly.pedidos.domain.Pedido;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PedidoAnuladoResponse(Long pedidoId, String tipo, Integer mesaNumero, String mozoUsername,
        BigDecimal total, String observaciones, LocalDateTime creadoEn, LocalDateTime anuladoEn) {
    public static PedidoAnuladoResponse from(Pedido pedido) {
        return new PedidoAnuladoResponse(pedido.getId(), pedido.getTipo().name(),
                pedido.getMesa() == null ? null : pedido.getMesa().getNumero(), pedido.getMozoUsername(),
                pedido.getTotal(), pedido.getObservaciones(), pedido.getCreadoEn(), pedido.getActualizadoEn());
    }
}
