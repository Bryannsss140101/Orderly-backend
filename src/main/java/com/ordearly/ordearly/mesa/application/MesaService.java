package com.ordearly.ordearly.mesa.application;

import com.ordearly.ordearly.mesa.domain.EstadoMesa;
import com.ordearly.ordearly.mesa.domain.Mesa;
import com.ordearly.ordearly.mesa.domain.MesaRepository;
import com.ordearly.ordearly.mesa.dto.CambiarEstadoMesaRequest;
import com.ordearly.ordearly.mesa.dto.MesaRequest;
import com.ordearly.ordearly.mesa.dto.MesaResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.Optional;

@Service
public class MesaService {
    private final MesaRepository mesaRepository;

    public MesaService(MesaRepository mesaRepository) {
        this.mesaRepository = mesaRepository;
    }

    @Transactional(readOnly = true)
    public List<MesaResponse> listarOperativas(Optional<EstadoMesa> estado) {
        if (estado.isPresent() && estado.get() == EstadoMesa.INACTIVA) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Use el endpoint de administración para consultar mesas inactivas");
        }
        List<Mesa> mesas = estado.map(mesaRepository::findByEstadoOrderByNumeroAsc)
                .orElseGet(() -> mesaRepository.findByEstadoNotOrderByNumeroAsc(EstadoMesa.INACTIVA));
        return mesas.stream().map(MesaResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<MesaResponse> listarTodas() {
        return mesaRepository.findAllByOrderByNumeroAsc().stream().map(MesaResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public MesaResponse obtenerPorId(Long id) {
        return MesaResponse.from(buscarEntidad(id));
    }

    @Transactional
    public MesaResponse crear(MesaRequest request) {
        if (mesaRepository.existsByNumero(request.numero())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya existe una mesa con el número " + request.numero());
        }
        Mesa mesa = new Mesa(request.numero(), request.capacidad(), request.zona().trim());
        return MesaResponse.from(mesaRepository.save(mesa));
    }

    @Transactional
    public MesaResponse actualizar(Long id, MesaRequest request) {
        Mesa mesa = buscarEntidad(id);
        if (mesaRepository.existsByNumeroAndIdNot(request.numero(), id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya existe otra mesa con el número " + request.numero());
        }
        mesa.setNumero(request.numero());
        mesa.setCapacidad(request.capacidad());
        mesa.setZona(request.zona().trim());
        return MesaResponse.from(mesaRepository.save(mesa));
    }

    @Transactional
    public MesaResponse cambiarEstado(Long id, CambiarEstadoMesaRequest request) {
        Mesa mesa = buscarEntidad(id);
        if (request.estado() == EstadoMesa.INACTIVA && mesa.getEstado() == EstadoMesa.OCUPADA) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No se puede desactivar una mesa ocupada");
        }
        if (mesa.getEstado() == EstadoMesa.INACTIVA && request.estado() == EstadoMesa.OCUPADA) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Primero debe habilitar la mesa a estado LIBRE");
        }
        mesa.setEstado(request.estado());
        return MesaResponse.from(mesaRepository.save(mesa));
    }

    private Mesa buscarEntidad(Long id) {
        return mesaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Mesa no encontrada"));
    }
}
