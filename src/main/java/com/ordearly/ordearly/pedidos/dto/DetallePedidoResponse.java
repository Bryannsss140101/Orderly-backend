package com.ordearly.ordearly.pedidos.dto;

import com.ordearly.ordearly.pedidos.domain.DetallePedido;
import java.math.BigDecimal;

public record DetallePedidoResponse(Long id, Long productoId, String productoNombre, String area, Integer cantidad,
        boolean paraLlevar, BigDecimal precioUnitario, BigDecimal cargoEnvaseUnitario, BigDecimal subtotal,
        BigDecimal cargoEnvaseTotal, String nota) {
    public static DetallePedidoResponse from(DetallePedido detalle) {
        return new DetallePedidoResponse(detalle.getId(), detalle.getProducto().getId(),
                detalle.getProducto().getNombre(), detalle.getProducto().getArea().name(), detalle.getCantidad(),
                detalle.isParaLlevar(), detalle.getPrecioUnitario(), detalle.getCargoEnvaseUnitario(), detalle.getSubtotal(),
                detalle.getCargoEnvaseTotal(), detalle.getNota());
    }
}
