package com.ordearly.ordearly.reportes.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record ResumenCajaResponse(LocalDate fechaInicio, LocalDate fechaFin, Long totalPedidosPagados,
        BigDecimal subtotalProductos, BigDecimal totalEnvases, BigDecimal totalRecaudado,
        Long totalPedidosAnulados, BigDecimal montoAnulado, List<VentaMetodoPagoResponse> desglosePorMetodoPago) {
}
