package com.ordearly.ordearly.caja.dto;

import com.ordearly.ordearly.caja.domain.GastoCaja;
import com.ordearly.ordearly.caja.domain.MetodoGastoCaja;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record GastoCajaResponse(Long id, String concepto, BigDecimal monto, MetodoGastoCaja metodoPago,
        LocalDateTime fechaHora) {
    public static GastoCajaResponse from(GastoCaja gasto) {
        return new GastoCajaResponse(gasto.getId(), gasto.getConcepto(), gasto.getMonto(),
                gasto.getMetodoPago(), gasto.getFechaHora());
    }
}
