package com.ordearly.ordearly.reportes.application;

import com.ordearly.ordearly.pedidos.domain.MetodoPago;
import com.ordearly.ordearly.reportes.domain.ReporteRepository;
import com.ordearly.ordearly.reportes.dto.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class ReporteService {
    private final ReporteRepository reporteRepository;

    public ReporteService(ReporteRepository reporteRepository) {
        this.reporteRepository = reporteRepository;
    }

    public ResumenCajaResponse obtenerResumenCaja(LocalDate desde, LocalDate hasta) {
        RangoFechas rango = resolverRango(desde, hasta);
        Object[] totales = extraerColumnas(reporteRepository.obtenerTotalesGenerales(rango.inicio(), rango.fin()));
        Object[] anulados = extraerColumnas(reporteRepository.obtenerTotalesAnulados(rango.inicio(), rango.fin()));

        List<VentaMetodoPagoResponse> metodos = reporteRepository
                .obtenerVentasPorMetodoPago(rango.inicio(), rango.fin()).stream()
                .map(this::extraerColumnas)
                .map(row -> new VentaMetodoPagoResponse((MetodoPago) row[0], comoLong(row[1]), comoBigDecimal(row[2])))
                .toList();

        return new ResumenCajaResponse(rango.desde(), rango.hasta(), comoLong(totales[0]),
                comoBigDecimal(totales[1]), comoBigDecimal(totales[2]), comoBigDecimal(totales[3]),
                comoLong(anulados[0]), comoBigDecimal(anulados[1]), metodos);
    }

    public List<TopProductoResponse> obtenerTopProductos(LocalDate desde, LocalDate hasta, int limite) {
        RangoFechas rango = resolverRango(desde, hasta);
        long maxResultados = limite > 0 ? limite : 10;
        return reporteRepository.obtenerTopProductos(rango.inicio(), rango.fin()).stream()
                .map(this::extraerColumnas)
                .map(row -> new TopProductoResponse(comoLong(row[0]), (String) row[1], row[2].toString(),
                        comoLong(row[3]), comoBigDecimal(row[4])))
                .limit(maxResultados)
                .toList();
    }

    public List<VentasMozoResponse> obtenerVentasPorMozo(LocalDate desde, LocalDate hasta) {
        RangoFechas rango = resolverRango(desde, hasta);
        return reporteRepository.obtenerVentasPorMozo(rango.inicio(), rango.fin()).stream()
                .map(this::extraerColumnas)
                .map(row -> new VentasMozoResponse((String) row[0], comoLong(row[1]), comoBigDecimal(row[2])))
                .toList();
    }

    public List<PedidoAnuladoResponse> obtenerPedidosAnulados(LocalDate desde, LocalDate hasta) {
        RangoFechas rango = resolverRango(desde, hasta);
        return reporteRepository.listarAnulados(rango.inicio(), rango.fin()).stream()
                .map(PedidoAnuladoResponse::from)
                .toList();
    }

    private RangoFechas resolverRango(LocalDate desde, LocalDate hasta) {
        LocalDate fechaDesde = desde == null ? LocalDate.now() : desde;
        LocalDate fechaHasta = hasta == null ? fechaDesde : hasta;
        if (fechaHasta.isBefore(fechaDesde)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La fecha 'hasta' no puede ser anterior a 'desde'");
        }
        return new RangoFechas(fechaDesde, fechaHasta, fechaDesde.atStartOfDay(), fechaHasta.atTime(LocalTime.MAX));
    }

    private Object[] extraerColumnas(Object resultado) {
        if (resultado instanceof Object[] columnas && columnas.length > 0
                && columnas[0] instanceof Object[] anidadas) {
            return anidadas;
        }
        return (Object[]) resultado;
    }

    private Long comoLong(Object valor) {
        return valor == null ? 0L : ((Number) valor).longValue();
    }

    private BigDecimal comoBigDecimal(Object valor) {
        if (valor == null) {
            return BigDecimal.ZERO;
        }
        if (valor instanceof BigDecimal decimal) {
            return decimal;
        }
        return BigDecimal.valueOf(((Number) valor).doubleValue());
    }

    private record RangoFechas(LocalDate desde, LocalDate hasta, LocalDateTime inicio, LocalDateTime fin) {
    }
}
