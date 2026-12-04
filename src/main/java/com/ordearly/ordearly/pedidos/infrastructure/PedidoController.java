package com.ordearly.ordearly.pedidos.infrastructure;

import com.ordearly.ordearly.pedidos.application.PedidoService;
import com.ordearly.ordearly.pedidos.domain.EstadoPedido;
import com.ordearly.ordearly.pedidos.dto.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/pedidos")
public class PedidoController {
    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN', 'MOZO')")
    public PedidoResponse crear(@Valid @RequestBody CrearPedidoRequest request, Authentication auth) {
        return pedidoService.crear(request, auth.getName());
    }

    @PostMapping("/{id}/items")
    @PreAuthorize("hasAnyRole('ADMIN', 'MOZO')")
    public PedidoResponse agregarItems(@PathVariable Long id, @Valid @RequestBody AgregarItemsRequest request) {
        return pedidoService.agregarItems(id, request);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MOZO', 'CHEF')")
    public List<PedidoResponse> listarTodos(@RequestParam(required = false) EstadoPedido estado) {
        return pedidoService.listarTodos(Optional.ofNullable(estado));
    }

    @GetMapping("/cocina")
    @PreAuthorize("hasAnyRole('ADMIN', 'CHEF')")
    public List<PedidoResponse> listarCocina() {
        return pedidoService.listarCocina();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MOZO', 'CHEF')")
    public PedidoResponse obtenerPorId(@PathVariable Long id) {
        return pedidoService.obtenerPorId(id);
    }

    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasAnyRole('ADMIN', 'MOZO', 'CHEF')")
    public PedidoResponse cambiarEstado(@PathVariable Long id,
            @Valid @RequestBody CambiarEstadoPedidoRequest request) {
        return pedidoService.cambiarEstado(id, request);
    }

    @PostMapping("/{id}/pagar")
    @PreAuthorize("hasAnyRole('ADMIN', 'MOZO')")
    public PedidoResponse pagarYCerrar(@PathVariable Long id, @Valid @RequestBody CerrarPedidoRequest request) {
        return pedidoService.pagarYCerrar(id, request);
    }
}
