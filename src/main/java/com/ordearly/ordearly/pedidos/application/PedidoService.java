package com.ordearly.ordearly.pedidos.application;

import com.ordearly.ordearly.caja.application.CajaService;
import com.ordearly.ordearly.caja.domain.MetodoPagoCaja;
import com.ordearly.ordearly.catalogo.application.ProductoService;
import com.ordearly.ordearly.catalogo.domain.AreaProducto;
import com.ordearly.ordearly.catalogo.domain.Producto;
import com.ordearly.ordearly.catalogo.domain.ProductoRepository;
import com.ordearly.ordearly.local.domain.Local;
import com.ordearly.ordearly.mesa.domain.EstadoMesa;
import com.ordearly.ordearly.mesa.domain.Mesa;
import com.ordearly.ordearly.mesa.domain.MesaRepository;
import com.ordearly.ordearly.pedidos.domain.*;
import com.ordearly.ordearly.pedidos.dto.*;
import org.springframework.http.HttpStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class PedidoService {
    private final PedidoRepository pedidoRepository;
    private final MesaRepository mesaRepository;
    private final ProductoRepository productoRepository;
    private final ProductoService productoService;
    private final CajaService cajaService;

    public PedidoService(PedidoRepository pedidoRepository, MesaRepository mesaRepository,
            ProductoRepository productoRepository, ProductoService productoService, CajaService cajaService) {
        this.pedidoRepository = pedidoRepository;
        this.mesaRepository = mesaRepository;
        this.productoRepository = productoRepository;
        this.productoService = productoService;
        this.cajaService = cajaService;
    }

    @Transactional
    public PedidoResponse crear(Local local, CrearPedidoRequest request, String mozoUsername) {
        Mesa mesa = null;
        if (request.tipo() == TipoPedido.SALON) {
            if (request.mesaId() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Un pedido en SALON requiere seleccionar una mesa");
            }
            mesa = mesaRepository.findByIdAndLocalId(request.mesaId(), local.getId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Mesa no encontrada"));
            if (mesa.getEstado() != EstadoMesa.LIBRE && mesa.getEstado() != EstadoMesa.RESERVADA) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "La mesa no está disponible para abrir un pedido");
            }
            if (pedidoRepository.existsByMesaIdAndEstadoNotIn(mesa.getId(),
                    List.of(EstadoPedido.PAGADO, EstadoPedido.CANCELADO))) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "Ya existe un pedido activo para esta mesa");
            }
            mesa.setEstado(EstadoMesa.OCUPADA);
            mesaRepository.save(mesa);
        } else if (request.mesaId() != null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Un pedido PARA_LLEVAR no debe tener mesa asignada");
        }

        Pedido pedido = new Pedido(local, request.tipo(), mesa, mozoUsername, request.clienteNombre(), request.observaciones());
        agregarDetalles(pedido, request.items());
        pedido.recalcularTotales();
        return PedidoResponse.from(pedidoRepository.save(pedido));
    }

    @Transactional
    public PedidoResponse agregarItems(Local local, Long pedidoId, AgregarItemsRequest request) {
        Pedido pedido = buscarEntidad(local, pedidoId);
        validarPedidoEditable(pedido);
        agregarDetalles(pedido, request.items());
        pedido.recalcularTotales();
        if (pedido.getEstado() == EstadoPedido.LISTO) {
            pedido.setEstado(EstadoPedido.PENDIENTE);
        }
        pedido.setActualizadoEn(LocalDateTime.now());
        return PedidoResponse.from(pedidoRepository.save(pedido));
    }

    @Transactional(readOnly = true)
    public Page<PedidoResponse> listarTodos(Local local, Optional<EstadoPedido> estado, Pageable pageable) {
        Pageable limitado = PageRequest.of(pageable.getPageNumber(), Math.min(pageable.getPageSize(), 100),
                pageable.getSort());
        Page<Pedido> pedidos = estado.map(value -> pedidoRepository.findByLocalIdAndEstadoOrderByCreadoEnDesc(local.getId(), value, limitado))
                .orElseGet(() -> pedidoRepository.findAllByLocalIdOrderByCreadoEnDesc(local.getId(), limitado));
        return pedidos.map(PedidoResponse::from);
    }

    @Transactional(readOnly = true)
    public List<PedidoResponse> listarCocina(Local local) {
        return pedidoRepository.findByLocalIdAndEstadoOrderByCreadoEnAsc(local.getId(), EstadoPedido.PENDIENTE)
                .stream().map(PedidoResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public PedidoResponse obtenerPorId(Local local, Long id) {
        return PedidoResponse.from(buscarPedidoDetallado(local, id));
    }

    @Transactional(readOnly = true)
    public PedidoResponse obtenerActivoPorMesa(Local local, Long mesaId) {
        Pedido pedido = pedidoRepository
                .findFirstByMesaIdAndLocalIdAndEstadoNotInOrderByCreadoEnDesc(mesaId, local.getId(),
                        List.of(EstadoPedido.PAGADO, EstadoPedido.CANCELADO))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "No hay un pedido activo para esta mesa"));
        return PedidoResponse.from(pedido);
    }

    @Transactional
    public PedidoResponse cambiarEstado(Local local, Long id, CambiarEstadoPedidoRequest request, boolean esChef, boolean esAdmin) {
        Pedido pedido = buscarEntidad(local, id);
        if (request.estado() == EstadoPedido.PAGADO) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Use el endpoint /pagar para cerrar y cobrar el pedido");
        }
        EstadoPedido estadoActual = pedido.getEstado();
        EstadoPedido estadoNuevo = request.estado();
        if (estadoActual == EstadoPedido.PAGADO || estadoActual == EstadoPedido.CANCELADO
                || estadoActual == EstadoPedido.ENTREGADO) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El pedido ya está en un estado final");
        }

        boolean transicionPermitida = esChef
                ? transicionDeCocinaPermitida(estadoActual, estadoNuevo)
                : transicionDeSalonPermitida(estadoActual, estadoNuevo)
                        || (esAdmin && transicionDeCocinaPermitida(estadoActual, estadoNuevo));
        if (!transicionPermitida) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "La transición de estado solicitada no está permitida");
        }

        if (estadoNuevo == EstadoPedido.CANCELADO) {
            for (DetallePedido detalle : pedido.getDetalles()) {
                Producto producto = detalle.getProducto();
                if (producto.getArea() == AreaProducto.ESTANTE) {
                    productoService.reponerStock(producto.getId(), pedido.getLocal(), detalle.getCantidad());
                }
            }
            liberarMesa(pedido);
        }

        pedido.setEstado(request.estado());
        pedido.setActualizadoEn(LocalDateTime.now());
        return PedidoResponse.from(pedidoRepository.save(pedido));
    }

    @Transactional
    public PedidoResponse pagarYCerrar(Local local, Long id, CerrarPedidoRequest request) {
        Pedido pedido = pedidoRepository.findForUpdateByIdAndLocalId(id, local.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pedido no encontrado"));
        if (pedido.getEstado() == EstadoPedido.PAGADO) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El pedido ya fue pagado");
        }
        if (pedido.getEstado() == EstadoPedido.CANCELADO) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No se puede cobrar un pedido cancelado");
        }
        if (request.pagos() == null || request.pagos().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Debe registrar al menos un pago");
        }
        if (request.pagos().stream().anyMatch(pago -> pago == null || pago.metodoPago() == null
                || pago.monto() == null || pago.monto().compareTo(BigDecimal.ZERO) <= 0
                || pago.monto().stripTrailingZeros().scale() > 2)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cada pago debe tener método y monto mayor a cero");
        }
        BigDecimal totalPagado = request.pagos().stream().map(pago -> pago.monto())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (totalPagado.compareTo(pedido.getTotal()) != 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La suma de los pagos debe coincidir exactamente con el total del pedido");
        }

        cajaService.registrarPagosPedido(pedido, request.pagos());
        pedido.setEstado(EstadoPedido.PAGADO);
        pedido.setMetodoPago(metodoPagoLegado(request.pagos()));
        pedido.setActualizadoEn(LocalDateTime.now());
        liberarMesa(pedido);
        return PedidoResponse.from(pedidoRepository.save(pedido));
    }

    private MetodoPago metodoPagoLegado(List<PagoParcialRequest> pagos) {
        if (pagos.size() != 1) {
            return null;
        }
        return switch (pagos.get(0).metodoPago()) {
            case EFECTIVO -> MetodoPago.EFECTIVO;
            case TARJETA -> MetodoPago.TARJETA;
            case YAPE, PLIN -> MetodoPago.YAPE_PLIN;
        };
    }

    private boolean transicionDeCocinaPermitida(EstadoPedido actual, EstadoPedido nuevo) {
        return actual == EstadoPedido.PENDIENTE && nuevo == EstadoPedido.LISTO;
    }

    private boolean transicionDeSalonPermitida(EstadoPedido actual, EstadoPedido nuevo) {
        return (actual == EstadoPedido.LISTO && nuevo == EstadoPedido.ENTREGADO)
                || (actual != EstadoPedido.ENTREGADO && nuevo == EstadoPedido.CANCELADO);
    }

    private void agregarDetalles(Pedido pedido, List<ItemPedidoRequest> items) {
        for (ItemPedidoRequest item : items) {
            productoService.descontarStock(item.productoId(), pedido.getLocal(), item.cantidad());
            Producto producto = productoRepository.findByIdAndEmpresaId(item.productoId(), pedido.getLocal().getEmpresa().getId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado"));
            boolean paraLlevar = pedido.getTipo() == TipoPedido.PARA_LLEVAR || item.paraLlevar();
            BigDecimal cargoEnvase = paraLlevar
                    ? producto.getCargoEnvase() : BigDecimal.ZERO.setScale(2);
            pedido.agregarDetalle(new DetallePedido(producto, item.cantidad(), paraLlevar,
                    cargoEnvase, item.nota()));
        }
    }

    private void validarPedidoEditable(Pedido pedido) {
        if (pedido.getEstado() == EstadoPedido.PAGADO || pedido.getEstado() == EstadoPedido.CANCELADO
                || pedido.getEstado() == EstadoPedido.ENTREGADO) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "No se pueden modificar pedidos entregados, pagados o cancelados");
        }
    }

    private void liberarMesa(Pedido pedido) {
        if (pedido.getMesa() != null) {
            pedido.getMesa().setEstado(EstadoMesa.LIBRE);
            mesaRepository.save(pedido.getMesa());
        }
    }

    private Pedido buscarEntidad(Local local, Long id) {
        return pedidoRepository.findDetailedByIdAndLocalId(id, local.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pedido no encontrado"));
    }

    private Pedido buscarPedidoDetallado(Local local, Long id) {
        return pedidoRepository.findDetailedByIdAndLocalId(id, local.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pedido no encontrado"));
    }
}
