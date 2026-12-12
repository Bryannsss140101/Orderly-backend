package com.ordearly.ordearly.caja.application;

import com.ordearly.ordearly.caja.domain.*;
import com.ordearly.ordearly.caja.dto.*;
import com.ordearly.ordearly.pedidos.domain.Pedido;
import com.ordearly.ordearly.local.domain.Local;
import com.ordearly.ordearly.pedidos.dto.PagoParcialRequest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CajaService {
    private final JornadaCajaRepository jornadaCajaRepository;
    private final PagoRepository pagoRepository;
    private final GastoCajaRepository gastoCajaRepository;

    public CajaService(JornadaCajaRepository jornadaCajaRepository, PagoRepository pagoRepository,
            GastoCajaRepository gastoCajaRepository) {
        this.jornadaCajaRepository = jornadaCajaRepository;
        this.pagoRepository = pagoRepository;
        this.gastoCajaRepository = gastoCajaRepository;
    }

    @Transactional
    public JornadaCajaResponse abrirJornada(Local local, AbrirJornadaRequest request) {
        if (jornadaCajaRepository.existsByLocalIdAndEstado(local.getId(), EstadoJornada.ABIERTA)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe una jornada de caja abierta");
        }
        LocalDateTime ahora = LocalDateTime.now();
        JornadaCaja jornada = new JornadaCaja(local, LocalDate.now(), request.montoApertura(), ahora);
        try {
            return JornadaCajaResponse.from(jornadaCajaRepository.saveAndFlush(jornada), BigDecimal.ZERO,
                    BigDecimal.ZERO);
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe una jornada de caja abierta", exception);
        }
    }

    @Transactional(readOnly = true)
    public JornadaCajaResponse obtenerJornadaActual(Local local) {
        JornadaCaja jornada = jornadaCajaRepository.findFirstByLocalIdAndEstadoOrderByFechaHoraAperturaDesc(local.getId(), EstadoJornada.ABIERTA)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "No hay una jornada de caja abierta"));
        return respuesta(jornada);
    }

    @Transactional(readOnly = true)
    public Page<JornadaCajaResponse> listarJornadas(Local local, Pageable pageable) {
        Pageable limitado = PageRequest.of(pageable.getPageNumber(), Math.min(pageable.getPageSize(), 100),
                Sort.by(Sort.Direction.DESC, "fechaHoraApertura"));
        Page<JornadaCaja> jornadas = jornadaCajaRepository.findAllByLocalIdOrderByFechaHoraAperturaDesc(local.getId(), limitado);
        List<Long> ids = jornadas.getContent().stream().map(JornadaCaja::getId).toList();
        if (ids.isEmpty()) {
            return jornadas.map(jornada -> JornadaCajaResponse.from(jornada, BigDecimal.ZERO, BigDecimal.ZERO));
        }
        Map<Long, BigDecimal> pagosPorJornada = agruparTotales(pagoRepository.totalesPorJornadas(ids));
        Map<Long, BigDecimal> gastosPorJornada = agruparTotales(gastoCajaRepository.totalesPorJornadas(ids));
        return jornadas.map(jornada -> JornadaCajaResponse.from(jornada,
                pagosPorJornada.getOrDefault(jornada.getId(), BigDecimal.ZERO),
                gastosPorJornada.getOrDefault(jornada.getId(), BigDecimal.ZERO)));
    }

    @Transactional(readOnly = true)
    public Page<PagoResponse> listarPagosActuales(Local local, Pageable pageable) {
        JornadaCaja jornada = jornadaActual(local);
        return pagoRepository.findByJornadaCajaIdOrderByFechaHoraDesc(jornada.getId(), limitar(pageable))
                .map(PagoResponse::from);
    }

    @Transactional(readOnly = true)
    public Page<GastoCajaResponse> listarGastosActuales(Local local, Pageable pageable) {
        JornadaCaja jornada = jornadaActual(local);
        return gastoCajaRepository.findByJornadaCajaIdOrderByFechaHoraDesc(jornada.getId(), limitar(pageable))
                .map(GastoCajaResponse::from);
    }

    @Transactional
    public JornadaCajaResponse registrarGasto(Local local, RegistrarGastoRequest request) {
        JornadaCaja jornada = jornadaAbiertaParaEscritura(local.getId(), HttpStatus.NOT_FOUND, "No hay una jornada de caja abierta");
        GastoCaja gasto = new GastoCaja(jornada, request.concepto().trim(), request.monto(),
                request.metodoPago(), LocalDateTime.now());
        gastoCajaRepository.save(gasto);
        return respuesta(jornada);
    }

    @Transactional
    public void registrarPagosPedido(Pedido pedido, List<PagoParcialRequest> pagos) {
        JornadaCaja jornada = jornadaAbiertaParaEscritura(pedido.getLocal().getId(), HttpStatus.BAD_REQUEST,
                "Debe abrir una jornada de caja antes de cobrar un pedido");
        for (PagoParcialRequest detallePago : pagos) {
            Pago pago = new Pago(pedido, jornada, detallePago.metodoPago(), detallePago.monto(), LocalDateTime.now());
            pagoRepository.save(pago);
        }
    }

    @Transactional
    public JornadaCajaResponse cerrarJornada(Local local, CerrarJornadaRequest request) {
        JornadaCaja jornada = jornadaAbiertaParaEscritura(local.getId(), HttpStatus.NOT_FOUND, "No hay una jornada de caja abierta");
        BigDecimal ventasEfectivo = pagoRepository.totalPorJornadaYMetodo(jornada.getId(), MetodoPagoCaja.EFECTIVO);
        BigDecimal egresosEfectivo = gastoCajaRepository.totalPorJornadaYMetodo(jornada.getId(), MetodoGastoCaja.EFECTIVO);
        BigDecimal efectivoEsperado = jornada.getMontoApertura().add(ventasEfectivo).subtract(egresosEfectivo);
        jornada.setMontoContado(request.montoContado());
        jornada.setDescuadre(request.montoContado().subtract(efectivoEsperado));
        jornada.setFechaHoraCierre(LocalDateTime.now());
        jornada.setEstado(EstadoJornada.CERRADA);
        return respuesta(jornadaCajaRepository.save(jornada));
    }

    private JornadaCaja jornadaActual(Local local) {
        return jornadaCajaRepository.findFirstByLocalIdAndEstadoOrderByFechaHoraAperturaDesc(local.getId(), EstadoJornada.ABIERTA)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "No hay una jornada de caja abierta"));
    }

    private JornadaCaja jornadaAbiertaParaEscritura(Long localId, HttpStatus status, String mensaje) {
        return jornadaCajaRepository.findForUpdateByLocalIdAndEstado(localId, EstadoJornada.ABIERTA)
                .orElseThrow(() -> new ResponseStatusException(status, mensaje));
    }

    private JornadaCajaResponse respuesta(JornadaCaja jornada) {
        return JornadaCajaResponse.from(jornada,
                pagoRepository.totalPorJornada(jornada.getId()),
                gastoCajaRepository.totalPorJornada(jornada.getId()));
    }

    private Pageable limitar(Pageable pageable) {
        return PageRequest.of(pageable.getPageNumber(), Math.min(pageable.getPageSize(), 100),
                Sort.by(Sort.Direction.DESC, "fechaHora"));
    }

    private Map<Long, BigDecimal> agruparTotales(List<Object[]> totales) {
        Map<Long, BigDecimal> resultado = new HashMap<>();
        for (Object[] fila : totales) {
            resultado.put(((Number) fila[0]).longValue(), (BigDecimal) fila[1]);
        }
        return resultado;
    }
}
