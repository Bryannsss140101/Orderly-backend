package com.ordearly.ordearly.local.dto;

import com.ordearly.ordearly.local.domain.Local;

public record LocalResponse(Long id, String nombre, boolean activo) {
    public static LocalResponse from(Local local) {
        return new LocalResponse(local.getId(), local.getNombre(), local.isActivo());
    }
}
