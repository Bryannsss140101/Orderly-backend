package com.ordearly.ordearly.catalogo.infrastructure;

import com.ordearly.ordearly.catalogo.application.ProductoService;
import com.ordearly.ordearly.catalogo.domain.AreaProducto;
import com.ordearly.ordearly.catalogo.dto.AjustarStockRequest;
import com.ordearly.ordearly.catalogo.dto.CambiarEstadoProductoRequest;
import com.ordearly.ordearly.catalogo.dto.ProductoRequest;
import com.ordearly.ordearly.catalogo.dto.ProductoResponse;
import com.ordearly.ordearly.local.application.LocalAccessService;
import com.ordearly.ordearly.local.domain.Local;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/productos")
public class ProductoController {
    private final ProductoService productoService;
    private final LocalAccessService localAccessService;

    public ProductoController(ProductoService productoService, LocalAccessService localAccessService) {
        this.productoService = productoService;
        this.localAccessService = localAccessService;
    }

    private Local local(Authentication auth, Long localId) {
        return localAccessService.exigirAcceso(auth.getName(), localId);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MOZO', 'CHEF')")
    public List<ProductoResponse> listarDisponibles(Authentication auth,
            @RequestHeader("X-Local-Id") Long localId,
            @RequestParam(required = false) AreaProducto area) {
        return productoService.listarDisponibles(local(auth, localId), area);
    }

    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public List<ProductoResponse> listarTodos(Authentication auth, @RequestHeader("X-Local-Id") Long localId) {
        return productoService.listarTodos(local(auth, localId));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MOZO', 'CHEF')")
    public ProductoResponse obtenerPorId(Authentication auth, @RequestHeader("X-Local-Id") Long localId,
            @PathVariable Long id) {
        return productoService.obtenerPorId(local(auth, localId), id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public ProductoResponse crear(Authentication auth, @RequestHeader("X-Local-Id") Long localId,
            @Valid @RequestBody ProductoRequest request) {
        return productoService.crear(local(auth, localId), request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ProductoResponse actualizar(Authentication auth, @RequestHeader("X-Local-Id") Long localId,
            @PathVariable Long id, @Valid @RequestBody ProductoRequest request) {
        return productoService.actualizar(local(auth, localId), id, request);
    }

    @PatchMapping("/{id}/stock")
    @PreAuthorize("hasRole('ADMIN')")
    public ProductoResponse ajustarStock(Authentication auth, @RequestHeader("X-Local-Id") Long localId,
            @PathVariable Long id, @Valid @RequestBody AjustarStockRequest request) {
        return productoService.ajustarStock(local(auth, localId), id, request);
    }

    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasRole('ADMIN')")
    public ProductoResponse cambiarEstado(Authentication auth, @RequestHeader("X-Local-Id") Long localId,
            @PathVariable Long id, @Valid @RequestBody CambiarEstadoProductoRequest request) {
        return productoService.cambiarEstado(local(auth, localId), id, request);
    }
}
