package com.ordearly.ordearly.caja.application;

import com.ordearly.ordearly.caja.domain.*;
import com.ordearly.ordearly.caja.dto.*;
import com.ordearly.ordearly.pedidos.domain.MetodoPago;
import com.ordearly.ordearly.pedidos.domain.Pedido;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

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
    public JornadaCajaResponse abrirJornada(AbrirJornadaRequest request) {
        if (jornadaCajaRepository.existsByEstado(EstadoJornada.ABIERTA)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe una jornada de caja abierta");
        }
        LocalDateTime ahora = LocalDateTime.now();
        JornadaCaja jornada = new JornadaCaja(LocalDate.now(), request.montoApertura(), ahora);
        return JornadaCajaResponse.from(jornadaCajaRepository.save(jornada));
    }

    @Transactional(readOnly = true)
    public JornadaCajaResponse obtenerJornadaActual() {
        JornadaCaja jornada = jornadaCajaRepository.findFirstByEstadoOrderByFechaHoraAperturaDesc(EstadoJornada.ABIERTA)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "No hay una jornada de caja abierta"));
        return JornadaCajaResponse.from(jornada);
    }

    @Transactional(readOnly = true)
    public List<JornadaCajaResponse> listarJornadas() {
        return jornadaCajaRepository.findAllByOrderByFechaHoraAperturaDesc().stream().map(jornada -> {
            return JornadaCajaResponse.from(jornada);
        }).toList();
    }

    @Transactional
    public JornadaCajaResponse registrarGasto(RegistrarGastoRequest request) {
        JornadaCaja jornada = obtenerAbierta(HttpStatus.NOT_FOUND, "No hay una jornada de caja abierta");
        GastoCaja gasto = new GastoCaja(jornada, request.concepto().trim(), request.monto(),
                request.metodoPago(), LocalDateTime.now());
        jornada.agregarGasto(gasto);
        gastoCajaRepository.save(gasto);
        return JornadaCajaResponse.from(jornada);
    }

    @Transactional
    public void registrarPagoPedido(Pedido pedido, MetodoPago metodoPedido) {
        JornadaCaja jornada = obtenerAbierta(HttpStatus.BAD_REQUEST,
                "Debe abrir una jornada de caja antes de cobrar un pedido");
        MetodoPagoCaja metodoPago = switch (metodoPedido) {
            case YAPE_PLIN -> MetodoPagoCaja.YAPE;
            case EFECTIVO -> MetodoPagoCaja.EFECTIVO;
            case TARJETA -> MetodoPagoCaja.TARJETA;
        };
        Pago pago = new Pago(pedido, jornada, metodoPago, pedido.getTotal(), LocalDateTime.now());
        jornada.agregarPago(pago);
        pagoRepository.save(pago);
    }

    @Transactional
    public JornadaCajaResponse cerrarJornada() {
        JornadaCaja jornada = obtenerAbierta(HttpStatus.NOT_FOUND, "No hay una jornada de caja abierta");
        jornada.setFechaHoraCierre(LocalDateTime.now());
        jornada.setEstado(EstadoJornada.CERRADA);
        JornadaCaja guardada = jornadaCajaRepository.save(jornada);
        return JornadaCajaResponse.from(guardada);
    }

    private JornadaCaja obtenerAbierta(HttpStatus status, String mensaje) {
        return jornadaCajaRepository.findFirstByEstadoOrderByFechaHoraAperturaDesc(EstadoJornada.ABIERTA)
                .orElseThrow(() -> new ResponseStatusException(status, mensaje));
    }

}
