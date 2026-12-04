package com.ordearly.ordearly.usuario.infrastructure;

import com.ordearly.ordearly.usuario.application.UsuarioService;
import com.ordearly.ordearly.usuario.dto.CambiarEstadoUsuarioRequest;
import com.ordearly.ordearly.usuario.dto.UsuarioResponse;
import jakarta.validation.Valid;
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
    public List<UsuarioResponse> listar() {
        return usuarioService.listar();
    }

    @PatchMapping("/{id}/estado")
    public UsuarioResponse cambiarEstado(@PathVariable Long id,
            @Valid @RequestBody CambiarEstadoUsuarioRequest request) {
        return usuarioService.cambiarEstado(id, request);
    }
}