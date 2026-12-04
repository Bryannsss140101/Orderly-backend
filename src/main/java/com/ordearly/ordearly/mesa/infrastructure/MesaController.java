package com.ordearly.ordearly.mesa.infrastructure;

import com.ordearly.ordearly.mesa.application.MesaService;
import com.ordearly.ordearly.mesa.domain.EstadoMesa;
import com.ordearly.ordearly.mesa.dto.CambiarEstadoMesaRequest;
import com.ordearly.ordearly.mesa.dto.MesaRequest;
import com.ordearly.ordearly.mesa.dto.MesaResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/mesas")
public class MesaController {
    private final MesaService mesaService;

    public MesaController(MesaService mesaService) {
        this.mesaService = mesaService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MOZO')")
    public List<MesaResponse> listarOperativas(@RequestParam(required = false) EstadoMesa estado) {
        return mesaService.listarOperativas(Optional.ofNullable(estado));
    }

    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public List<MesaResponse> listarTodas() {
        return mesaService.listarTodas();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MOZO')")
    public MesaResponse obtenerPorId(@PathVariable Long id) {
        return mesaService.obtenerPorId(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public MesaResponse crear(@Valid @RequestBody MesaRequest request) {
        return mesaService.crear(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public MesaResponse actualizar(@PathVariable Long id, @Valid @RequestBody MesaRequest request) {
        return mesaService.actualizar(id, request);
    }

    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasAnyRole('ADMIN', 'MOZO')")
    public MesaResponse cambiarEstado(@PathVariable Long id,
            @Valid @RequestBody CambiarEstadoMesaRequest request) {
        return mesaService.cambiarEstado(id, request);
    }
}
