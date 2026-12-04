package com.ordearly.ordearly.caja.dto;

import com.ordearly.ordearly.caja.domain.JornadaCaja;
import com.ordearly.ordearly.caja.domain.Pago;
import com.ordearly.ordearly.caja.domain.GastoCaja;
import com.ordearly.ordearly.caja.domain.EstadoJornada;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record JornadaCajaResponse(Long id, LocalDate fecha, BigDecimal montoApertura,
        LocalDateTime fechaHoraApertura, LocalDateTime fechaHoraCierre, EstadoJornada estado,
        BigDecimal totalPagos, BigDecimal totalGastos, BigDecimal saldoNeto,
        List<PagoResponse> pagos, List<GastoCajaResponse> gastos) {
    public static JornadaCajaResponse from(JornadaCaja jornada) {
        List<PagoResponse> pagos = jornada.getPagos().stream().map(PagoResponse::from).toList();
        List<GastoCajaResponse> gastos = jornada.getGastos().stream().map(GastoCajaResponse::from).toList();
        BigDecimal totalPagos = jornada.getPagos().stream().map(Pago::getMonto)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalGastos = jornada.getGastos().stream().map(GastoCaja::getMonto)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal saldoNeto = jornada.getMontoApertura().add(totalPagos).subtract(totalGastos);
        return new JornadaCajaResponse(jornada.getId(), jornada.getFecha(), jornada.getMontoApertura(),
                jornada.getFechaHoraApertura(), jornada.getFechaHoraCierre(), jornada.getEstado(),
                totalPagos, totalGastos, saldoNeto, pagos, gastos);
    }
}
