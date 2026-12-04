package com.ordearly.ordearly.mesa.dto;

import com.ordearly.ordearly.mesa.domain.EstadoMesa;
import com.ordearly.ordearly.mesa.domain.Mesa;

public record MesaResponse(Long id, Integer numero, Integer capacidad, String zona, EstadoMesa estado) {
    public static MesaResponse from(Mesa mesa) {
        return new MesaResponse(mesa.getId(), mesa.getNumero(), mesa.getCapacidad(), mesa.getZona(), mesa.getEstado());
    }
}
