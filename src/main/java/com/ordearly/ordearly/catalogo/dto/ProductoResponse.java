package com.ordearly.ordearly.catalogo.dto;

import com.ordearly.ordearly.catalogo.domain.InventarioLocal;
import com.ordearly.ordearly.catalogo.domain.Producto;
import com.ordearly.ordearly.catalogo.domain.AreaProducto;
import java.math.BigDecimal;

public record ProductoResponse(Long id, String nombre, String categoria, AreaProducto area,
        BigDecimal precioVenta, BigDecimal cargoEnvase, Integer stock, boolean disponible) {
    public static ProductoResponse from(Producto producto, InventarioLocal inventario) {
        return new ProductoResponse(producto.getId(), producto.getNombre(), producto.getCategoria(),
                producto.getArea(), producto.getPrecioVenta(), producto.getCargoEnvase(),
                inventario == null ? null : inventario.getStock(), inventario != null && inventario.isDisponible());
    }
}
