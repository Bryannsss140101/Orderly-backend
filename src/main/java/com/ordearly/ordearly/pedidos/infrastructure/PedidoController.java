package com.ordearly.ordearly.pedidos.infrastructure;

import com.ordearly.ordearly.local.application.LocalAccessService;
import com.ordearly.ordearly.local.domain.Local;
import com.ordearly.ordearly.pedidos.application.PedidoService;
import com.ordearly.ordearly.pedidos.domain.EstadoPedido;
import com.ordearly.ordearly.pedidos.dto.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/pedidos")
public class PedidoController {
    private final PedidoService pedidoService;
    private final LocalAccessService localAccessService;

    public PedidoController(PedidoService pedidoService, LocalAccessService localAccessService) {
        this.pedidoService = pedidoService;
        this.localAccessService = localAccessService;
    }

    private Local local(Authentication auth, Long localId) {
        return localAccessService.exigirAcceso(auth.getName(), localId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN', 'MOZO')")
    public PedidoResponse crear(@RequestHeader("X-Local-Id") Long localId, Authentication auth,
            @Valid @RequestBody CrearPedidoRequest request) {
        return pedidoService.crear(local(auth, localId), request, auth.getName());
    }

    @PostMapping("/{id}/items")
    @PreAuthorize("hasAnyRole('ADMIN', 'MOZO')")
    public PedidoResponse agregarItems(@RequestHeader("X-Local-Id") Long localId, Authentication auth,
            @PathVariable Long id, @Valid @RequestBody AgregarItemsRequest request) {
        return pedidoService.agregarItems(local(auth, localId), id, request);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MOZO', 'CHEF')")
    public Page<PedidoResponse> listarTodos(@RequestHeader("X-Local-Id") Long localId, Authentication auth,
            @RequestParam(required = false) EstadoPedido estado,
            @PageableDefault(size = 25, sort = "creadoEn", direction = Sort.Direction.DESC) Pageable pageable) {
        return pedidoService.listarTodos(local(auth, localId), Optional.ofNullable(estado), pageable);
    }

    @GetMapping("/cocina")
    @PreAuthorize("hasAnyRole('ADMIN', 'MOZO', 'CHEF')")
    public List<PedidoResponse> listarCocina(@RequestHeader("X-Local-Id") Long localId, Authentication auth) {
        return pedidoService.listarCocina(local(auth, localId));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MOZO', 'CHEF')")
    public PedidoResponse obtenerPorId(@RequestHeader("X-Local-Id") Long localId, Authentication auth,
            @PathVariable Long id) {
        return pedidoService.obtenerPorId(local(auth, localId), id);
    }

    @GetMapping("/mesa/{mesaId}/activo")
    @PreAuthorize("hasAnyRole('ADMIN', 'MOZO')")
    public PedidoResponse obtenerActivoPorMesa(@RequestHeader("X-Local-Id") Long localId, Authentication auth,
            @PathVariable Long mesaId) {
        return pedidoService.obtenerActivoPorMesa(local(auth, localId), mesaId);
    }

    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasAnyRole('ADMIN', 'MOZO', 'CHEF')")
    public PedidoResponse cambiarEstado(@RequestHeader("X-Local-Id") Long localId, Authentication authentication,
            @PathVariable Long id, @Valid @RequestBody CambiarEstadoPedidoRequest request) {
        boolean esChef = authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_CHEF"));
        boolean esAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
        return pedidoService.cambiarEstado(local(authentication, localId), id, request, esChef, esAdmin);
    }

    @PostMapping("/{id}/pagar")
    @PreAuthorize("hasAnyRole('ADMIN', 'MOZO')")
    public PedidoResponse pagarYCerrar(@RequestHeader("X-Local-Id") Long localId, Authentication auth,
            @PathVariable Long id, @Valid @RequestBody CerrarPedidoRequest request) {
        return pedidoService.pagarYCerrar(local(auth, localId), id, request);
    }
}
