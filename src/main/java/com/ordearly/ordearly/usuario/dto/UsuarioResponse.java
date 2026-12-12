package com.ordearly.ordearly.usuario.dto;

import com.ordearly.ordearly.usuario.domain.Usuario;

public record UsuarioResponse(Long id, String nombre, String username, String rol, boolean activo,
        Long empresaId, Long localId) {
    public static UsuarioResponse from(Usuario usuario) {
        return new UsuarioResponse(usuario.getId(), usuario.getNombre(), usuario.getUsername(),
                usuario.getRol().name(), usuario.isActivo(), usuario.getEmpresa().getId(),
                usuario.getLocal() == null ? null : usuario.getLocal().getId());
    }
}
