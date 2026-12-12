package com.ordearly.ordearly.usuario.infrastructure;

import com.ordearly.ordearly.usuario.application.UsuarioService;
import com.ordearly.ordearly.usuario.dto.CambiarEstadoUsuarioRequest;
import com.ordearly.ordearly.usuario.dto.UsuarioResponse;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/usuarios")
public class UsuarioController {
    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public List<UsuarioResponse> listar(Authentication authentication, @RequestHeader("X-Local-Id") Long localId) {
        return usuarioService.listar(authentication.getName(), localId);
    }

    @DeleteMapping("/{id}")
    public void eliminar(Authentication authentication, @PathVariable Long id) {
        usuarioService.eliminar(authentication.getName(), id);
    }
    @PatchMapping("/{id}/estado")
    public UsuarioResponse cambiarEstado(Authentication authentication, @PathVariable Long id,
            @Valid @RequestBody CambiarEstadoUsuarioRequest request) {
        return usuarioService.cambiarEstado(authentication.getName(), id, request);
    }
}
