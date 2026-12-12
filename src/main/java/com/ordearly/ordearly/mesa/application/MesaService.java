package com.ordearly.ordearly.mesa.application;

import com.ordearly.ordearly.local.domain.Local;
import com.ordearly.ordearly.mesa.domain.EstadoMesa;
import com.ordearly.ordearly.mesa.domain.Mesa;
import com.ordearly.ordearly.mesa.domain.MesaRepository;
import com.ordearly.ordearly.mesa.dto.CambiarEstadoMesaRequest;
import com.ordearly.ordearly.mesa.dto.MesaRequest;
import com.ordearly.ordearly.mesa.dto.MesaResponse;
import com.ordearly.ordearly.pedidos.domain.EstadoPedido;
import com.ordearly.ordearly.pedidos.domain.PedidoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.Optional;

@Service
public class MesaService {
    private final MesaRepository mesaRepository;
    private final PedidoRepository pedidoRepository;

    public MesaService(MesaRepository mesaRepository, PedidoRepository pedidoRepository) {
        this.mesaRepository = mesaRepository;
        this.pedidoRepository = pedidoRepository;
    }

    @Transactional(readOnly = true)
    public List<MesaResponse> listarOperativas(Local local, Optional<EstadoMesa> estado) {
        List<Mesa> mesas = estado.map(value -> mesaRepository.findByLocalIdAndEstadoOrderByNumeroAsc(local.getId(), value))
                .orElseGet(() -> mesaRepository.findByLocalIdOrderByNumeroAsc(local.getId()));
        return mesas.stream().map(MesaResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<MesaResponse> listarTodas(Local local) {
        return mesaRepository.findByLocalIdOrderByNumeroAsc(local.getId()).stream().map(MesaResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public MesaResponse obtenerPorId(Local local, Long id) {
        return MesaResponse.from(buscarEntidad(local, id));
    }

    @Transactional
    public MesaResponse crear(Local local, MesaRequest request) {
        if (mesaRepository.existsByLocalIdAndNumero(local.getId(), request.numero())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya existe una mesa con el número " + request.numero() + " en este local");
        }
        Mesa mesa = new Mesa(local, request.numero(), request.capacidad(), normalizarZona(request.zona()));
        return MesaResponse.from(mesaRepository.save(mesa));
    }

    @Transactional
    public MesaResponse actualizar(Local local, Long id, MesaRequest request) {
        Mesa mesa = buscarEntidad(local, id);
        if (mesaRepository.existsByLocalIdAndNumeroAndIdNot(local.getId(), request.numero(), id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya existe otra mesa con el número " + request.numero() + " en este local");
        }
        mesa.setNumero(request.numero());
        mesa.setCapacidad(request.capacidad());
        mesa.setZona(normalizarZona(request.zona()));
        return MesaResponse.from(mesaRepository.save(mesa));
    }

    @Transactional
    public MesaResponse cambiarEstado(Local local, Long id, CambiarEstadoMesaRequest request) {
        Mesa mesa = buscarEntidad(local, id);
        mesa.setEstado(request.estado());
        return MesaResponse.from(mesaRepository.save(mesa));
    }

    @Transactional
    public void eliminar(Local local, Long id) {
        Mesa mesa = buscarEntidad(local, id);
        if (pedidoRepository.existsByMesaIdAndEstadoNotIn(id, List.of(EstadoPedido.PAGADO, EstadoPedido.CANCELADO))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "No se puede eliminar una mesa que tiene un pedido activo");
        }
        pedidoRepository.desvincularMesa(id);
        mesaRepository.delete(mesa);
    }

    private String normalizarZona(String zona) {
        return zona == null || zona.isBlank() ? "SALON" : zona.trim();
    }

    private Mesa buscarEntidad(Local local, Long id) {
        return mesaRepository.findByIdAndLocalId(id, local.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Mesa no encontrada"));
    }
}
