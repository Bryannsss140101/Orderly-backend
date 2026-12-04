package com.ordearly.ordearly.pedidos.dto;

import com.ordearly.ordearly.pedidos.domain.Pedido;
import com.ordearly.ordearly.pedidos.domain.TipoPedido;
import com.ordearly.ordearly.pedidos.domain.EstadoPedido;
import com.ordearly.ordearly.pedidos.domain.MetodoPago;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record PedidoResponse(Long id, TipoPedido tipo, EstadoPedido estado, Long mesaId, Integer mesaNumero,
        String mozoUsername, String clienteNombre, String observaciones, BigDecimal subtotalProductos,
        BigDecimal totalEnvases, BigDecimal total, MetodoPago metodoPago, LocalDateTime creadoEn,
        LocalDateTime actualizadoEn, List<DetallePedidoResponse> items) {
    public static PedidoResponse from(Pedido pedido) {
        return new PedidoResponse(pedido.getId(), pedido.getTipo(), pedido.getEstado(),
                pedido.getMesa() == null ? null : pedido.getMesa().getId(),
                pedido.getMesa() == null ? null : pedido.getMesa().getNumero(), pedido.getMozoUsername(),
                pedido.getClienteNombre(), pedido.getObservaciones(), pedido.getSubtotalProductos(),
                pedido.getTotalEnvases(), pedido.getTotal(), pedido.getMetodoPago(), pedido.getCreadoEn(),
                pedido.getActualizadoEn(), pedido.getDetalles().stream().map(DetallePedidoResponse::from).toList());
    }
}
