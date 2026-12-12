package com.ordearly.ordearly.caja.dto;

import com.ordearly.ordearly.caja.domain.JornadaCaja;
import com.ordearly.ordearly.caja.domain.EstadoJornada;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record JornadaCajaResponse(Long id, LocalDate fecha, BigDecimal montoApertura,
        LocalDateTime fechaHoraApertura, LocalDateTime fechaHoraCierre, EstadoJornada estado,
        BigDecimal totalPagos, BigDecimal totalGastos, BigDecimal saldoNeto,
        BigDecimal montoContado, BigDecimal descuadre) {
    public static JornadaCajaResponse from(JornadaCaja jornada, BigDecimal totalPagos, BigDecimal totalGastos) {
        BigDecimal saldoNeto = jornada.getMontoApertura().add(totalPagos).subtract(totalGastos);
        return new JornadaCajaResponse(jornada.getId(), jornada.getFecha(), jornada.getMontoApertura(),
                jornada.getFechaHoraApertura(), jornada.getFechaHoraCierre(), jornada.getEstado(),
                totalPagos, totalGastos, saldoNeto, jornada.getMontoContado(), jornada.getDescuadre());
    }
}
