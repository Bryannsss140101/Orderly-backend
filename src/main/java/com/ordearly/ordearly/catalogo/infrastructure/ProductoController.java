package com.ordearly.ordearly.catalogo.infrastructure;

import com.ordearly.ordearly.catalogo.application.ProductoService;
import com.ordearly.ordearly.catalogo.domain.AreaProducto;
import com.ordearly.ordearly.catalogo.dto.AjustarStockRequest;
import com.ordearly.ordearly.catalogo.dto.CambiarEstadoProductoRequest;
import com.ordearly.ordearly.catalogo.dto.ProductoRequest;
import com.ordearly.ordearly.catalogo.dto.ProductoResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/productos")
public class ProductoController {
    private final ProductoService productoService;

    public ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MOZO', 'CHEF')")
    public List<ProductoResponse> listarDisponibles(@RequestParam(required = false) AreaProducto area) {
        return productoService.listarDisponibles(Optional.ofNullable(area));
    }

    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public List<ProductoResponse> listarTodos() {
        return productoService.listarTodos();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MOZO', 'CHEF')")
    public ProductoResponse obtenerPorId(@PathVariable Long id) {
        return productoService.obtenerPorId(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public ProductoResponse crear(@Valid @RequestBody ProductoRequest request) {
        return productoService.crear(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ProductoResponse actualizar(@PathVariable Long id, @Valid @RequestBody ProductoRequest request) {
        return productoService.actualizar(id, request);
    }

    @PatchMapping("/{id}/stock")
    @PreAuthorize("hasRole('ADMIN')")
    public ProductoResponse ajustarStock(@PathVariable Long id, @Valid @RequestBody AjustarStockRequest request) {
        return productoService.ajustarStock(id, request);
    }

    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasRole('ADMIN')")
    public ProductoResponse cambiarEstado(@PathVariable Long id,
            @Valid @RequestBody CambiarEstadoProductoRequest request) {
        return productoService.cambiarEstado(id, request);
    }
}
