package com.ordearly.ordearly.mesa.infrastructure;

import com.ordearly.ordearly.local.application.LocalAccessService;
import com.ordearly.ordearly.local.domain.Local;
import com.ordearly.ordearly.mesa.application.MesaService;
import com.ordearly.ordearly.mesa.domain.EstadoMesa;
import com.ordearly.ordearly.mesa.dto.CambiarEstadoMesaRequest;
import com.ordearly.ordearly.mesa.dto.MesaRequest;
import com.ordearly.ordearly.mesa.dto.MesaResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/mesas")
public class MesaController {
    private final MesaService mesaService;
    private final LocalAccessService localAccessService;

    public MesaController(MesaService mesaService, LocalAccessService localAccessService) {
        this.mesaService = mesaService;
        this.localAccessService = localAccessService;
    }

    private Local local(Authentication auth, Long localId) {
        return localAccessService.exigirAcceso(auth.getName(), localId);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MOZO')")
    public List<MesaResponse> listarOperativas(Authentication auth, @RequestHeader("X-Local-Id") Long localId,
            @RequestParam(required = false) EstadoMesa estado) {
        return mesaService.listarOperativas(local(auth, localId), Optional.ofNullable(estado));
    }

    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public List<MesaResponse> listarTodas(Authentication auth, @RequestHeader("X-Local-Id") Long localId) {
        return mesaService.listarTodas(local(auth, localId));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MOZO')")
    public MesaResponse obtenerPorId(Authentication auth, @RequestHeader("X-Local-Id") Long localId,
            @PathVariable Long id) {
        return mesaService.obtenerPorId(local(auth, localId), id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public MesaResponse crear(Authentication auth, @RequestHeader("X-Local-Id") Long localId,
            @Valid @RequestBody MesaRequest request) {
        return mesaService.crear(local(auth, localId), request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public MesaResponse actualizar(Authentication auth, @RequestHeader("X-Local-Id") Long localId,
            @PathVariable Long id, @Valid @RequestBody MesaRequest request) {
        return mesaService.actualizar(local(auth, localId), id, request);
    }

    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasAnyRole('ADMIN', 'MOZO')")
    public MesaResponse cambiarEstado(Authentication auth, @RequestHeader("X-Local-Id") Long localId,
            @PathVariable Long id, @Valid @RequestBody CambiarEstadoMesaRequest request) {
        return mesaService.cambiarEstado(local(auth, localId), id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void eliminar(Authentication auth, @RequestHeader("X-Local-Id") Long localId, @PathVariable Long id) {
        mesaService.eliminar(local(auth, localId), id);
    }
}
