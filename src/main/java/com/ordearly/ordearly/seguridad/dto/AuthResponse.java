package com.ordearly.ordearly.seguridad.dto;

public record AuthResponse(String token, Long id, String username, String nombre, String rol,
        Long empresaId, Long localId) {
}
