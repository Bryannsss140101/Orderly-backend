package com.ordearly.ordearly.pedidos.application;

import com.ordearly.ordearly.caja.application.CajaService;
import com.ordearly.ordearly.catalogo.application.ProductoService;
import com.ordearly.ordearly.catalogo.domain.AreaProducto;
import com.ordearly.ordearly.catalogo.domain.Producto;
import com.ordearly.ordearly.catalogo.domain.ProductoRepository;
import com.ordearly.ordearly.mesa.domain.EstadoMesa;
import com.ordearly.ordearly.mesa.domain.Mesa;
import com.ordearly.ordearly.mesa.domain.MesaRepository;
import com.ordearly.ordearly.pedidos.domain.*;
import com.ordearly.ordearly.pedidos.dto.*;
import org.springframework.http.HttpStatus;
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
    public PedidoResponse crear(CrearPedidoRequest request, String mozoUsername) {
        Mesa mesa = null;
        if (request.tipo() == TipoPedido.SALON) {
            if (request.mesaId() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Un pedido en SALON requiere seleccionar una mesa");
            }
            mesa = mesaRepository.findById(request.mesaId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Mesa no encontrada"));
            if (mesa.getEstado() != EstadoMesa.LIBRE && mesa.getEstado() != EstadoMesa.RESERVADA) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "La mesa no está disponible para abrir un pedido");
            }
            if (pedidoRepository.existsByMesaIdAndEstadoNotIn(mesa.getId(),
                    List.of(EstadoPedido.PAGADO, EstadoPedido.ANULADO))) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "Ya existe un pedido activo para esta mesa");
            }
            mesa.setEstado(EstadoMesa.OCUPADA);
            mesaRepository.save(mesa);
        } else if (request.mesaId() != null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Un pedido PARA_LLEVAR no debe tener mesa asignada");
        }

        Pedido pedido = new Pedido(request.tipo(), mesa, mozoUsername, request.clienteNombre(), request.observaciones());
        agregarDetalles(pedido, request.items());
        pedido.recalcularTotales();
        return PedidoResponse.from(pedidoRepository.save(pedido));
    }

    @Transactional
    public PedidoResponse agregarItems(Long pedidoId, AgregarItemsRequest request) {
        Pedido pedido = buscarEntidad(pedidoId);
        validarPedidoEditable(pedido);
        agregarDetalles(pedido, request.items());
        pedido.recalcularTotales();
        if (pedido.getEstado() == EstadoPedido.LISTO || pedido.getEstado() == EstadoPedido.ENTREGADO) {
            pedido.setEstado(EstadoPedido.ABIERTO);
        }
        pedido.setActualizadoEn(LocalDateTime.now());
        return PedidoResponse.from(pedidoRepository.save(pedido));
    }

    @Transactional(readOnly = true)
    public List<PedidoResponse> listarTodos(Optional<EstadoPedido> estado) {
        List<Pedido> pedidos = estado.map(pedidoRepository::findByEstadoOrderByCreadoEnDesc)
                .orElseGet(pedidoRepository::findAllByOrderByCreadoEnDesc);
        return pedidos.stream().map(PedidoResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<PedidoResponse> listarCocina() {
        return pedidoRepository.findByEstadoInOrderByCreadoEnAsc(
                List.of(EstadoPedido.ABIERTO, EstadoPedido.EN_PREPARACION))
                .stream().map(PedidoResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public PedidoResponse obtenerPorId(Long id) {
        return PedidoResponse.from(buscarEntidad(id));
    }

    @Transactional
    public PedidoResponse cambiarEstado(Long id, CambiarEstadoPedidoRequest request) {
        Pedido pedido = buscarEntidad(id);
        if (request.estado() == EstadoPedido.PAGADO) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Use el endpoint /pagar para cerrar y cobrar el pedido");
        }
        validarPedidoEditable(pedido);

        if (request.estado() == EstadoPedido.ANULADO) {
            for (DetallePedido detalle : pedido.getDetalles()) {
                Producto producto = detalle.getProducto();
                if (producto.getArea() == AreaProducto.ESTANTE) {
                    producto.setStock(producto.getStock() + detalle.getCantidad());
                    productoRepository.save(producto);
                }
            }
            liberarMesa(pedido);
        }

        pedido.setEstado(request.estado());
        pedido.setActualizadoEn(LocalDateTime.now());
        return PedidoResponse.from(pedidoRepository.save(pedido));
    }

    @Transactional
    public PedidoResponse pagarYCerrar(Long id, CerrarPedidoRequest request) {
        Pedido pedido = buscarEntidad(id);
        validarPedidoEditable(pedido);
        pedido.setEstado(EstadoPedido.PAGADO);
        pedido.setMetodoPago(request.metodoPago());
        pedido.setActualizadoEn(LocalDateTime.now());
        cajaService.registrarPagoPedido(pedido, request.metodoPago());
        liberarMesa(pedido);
        return PedidoResponse.from(pedidoRepository.save(pedido));
    }

    private void agregarDetalles(Pedido pedido, List<ItemPedidoRequest> items) {
        for (ItemPedidoRequest item : items) {
            productoService.descontarStock(item.productoId(), item.cantidad());
            Producto producto = productoRepository.findById(item.productoId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado"));
            BigDecimal cargoEnvase = pedido.getTipo() == TipoPedido.PARA_LLEVAR
                    ? producto.getCargoEnvase() : BigDecimal.ZERO.setScale(2);
            pedido.agregarDetalle(new DetallePedido(producto, item.cantidad(), cargoEnvase, item.nota()));
        }
    }

    private void validarPedidoEditable(Pedido pedido) {
        if (pedido.getEstado() == EstadoPedido.PAGADO || pedido.getEstado() == EstadoPedido.ANULADO) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "No se pueden modificar pedidos pagados o anulados");
        }
    }

    private void liberarMesa(Pedido pedido) {
        if (pedido.getMesa() != null) {
            pedido.getMesa().setEstado(EstadoMesa.LIBRE);
            mesaRepository.save(pedido.getMesa());
        }
    }

    private Pedido buscarEntidad(Long id) {
        return pedidoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pedido no encontrado"));
    }
}
