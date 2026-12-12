package com.ordearly.ordearly.reportes.application;

import com.ordearly.ordearly.caja.domain.MetodoPagoCaja;
import com.ordearly.ordearly.local.domain.Local;
import com.ordearly.ordearly.reportes.domain.ReporteRepository;
import com.ordearly.ordearly.reportes.dto.*;
import org.springframework.http.HttpStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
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

    public ResumenCajaResponse obtenerResumenCaja(Local local, LocalDate desde, LocalDate hasta) {
        RangoFechas rango = resolverRango(desde, hasta);
        Object[] totales = extraerColumnas(reporteRepository.obtenerTotalesGenerales(local.getId(), rango.inicio(), rango.fin()));
        Object[] cancelados = extraerColumnas(reporteRepository.obtenerTotalesCancelados(local.getId(), rango.inicio(), rango.fin()));

        List<VentaMetodoPagoResponse> metodos = reporteRepository
                .obtenerVentasPorMetodoPago(local.getId(), rango.inicio(), rango.fin()).stream()
                .map(this::extraerColumnas)
                .map(row -> new VentaMetodoPagoResponse((MetodoPagoCaja) row[0], comoLong(row[1]),
                        comoBigDecimal(row[2])))
                .toList();

        return new ResumenCajaResponse(rango.desde(), rango.hasta(), comoLong(totales[0]),
                comoBigDecimal(totales[1]), comoBigDecimal(totales[2]), comoBigDecimal(totales[3]),
                comoLong(cancelados[0]), comoBigDecimal(cancelados[1]), metodos);
    }

    public List<TopProductoResponse> obtenerTopProductos(Local local, LocalDate desde, LocalDate hasta, int limite) {
        RangoFechas rango = resolverRango(desde, hasta);
        int maxResultados = limite > 0 ? Math.min(limite, 100) : 10;
        Slice<Object[]> pagina = reporteRepository.obtenerTopProductos(local.getId(), rango.inicio(), rango.fin(),
                PageRequest.of(0, maxResultados));
        return pagina.getContent().stream()
                .map(this::extraerColumnas)
                .map(row -> new TopProductoResponse(comoLong(row[0]), (String) row[1], row[2].toString(),
                        comoLong(row[3]), comoBigDecimal(row[4])))
                .toList();
    }

    public List<VentasMozoResponse> obtenerVentasPorMozo(Local local, LocalDate desde, LocalDate hasta) {
        RangoFechas rango = resolverRango(desde, hasta);
        return reporteRepository.obtenerVentasPorMozo(local.getId(), rango.inicio(), rango.fin()).stream()
                .map(this::extraerColumnas)
                .map(row -> new VentasMozoResponse((String) row[0], comoLong(row[1]), comoBigDecimal(row[2])))
                .toList();
    }

    public Page<PedidoCanceladoResponse> obtenerPedidosCancelados(Local local, LocalDate desde, LocalDate hasta,
            Pageable pageable) {
        RangoFechas rango = resolverRango(desde, hasta);
        Pageable limitado = PageRequest.of(pageable.getPageNumber(), Math.min(pageable.getPageSize(), 100),
                pageable.getSort());
        return reporteRepository.listarCancelados(local.getId(), rango.inicio(), rango.fin(), limitado)
                .map(PedidoCanceladoResponse::from);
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
