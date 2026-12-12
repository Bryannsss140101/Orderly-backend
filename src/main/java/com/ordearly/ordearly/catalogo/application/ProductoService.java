package com.ordearly.ordearly.catalogo.application;

import com.ordearly.ordearly.catalogo.domain.AreaProducto;
import com.ordearly.ordearly.catalogo.domain.InventarioLocal;
import com.ordearly.ordearly.catalogo.domain.InventarioLocalRepository;
import com.ordearly.ordearly.catalogo.domain.Producto;
import com.ordearly.ordearly.catalogo.domain.ProductoRepository;
import com.ordearly.ordearly.catalogo.dto.AjustarStockRequest;
import com.ordearly.ordearly.catalogo.dto.CambiarEstadoProductoRequest;
import com.ordearly.ordearly.catalogo.dto.ProductoRequest;
import com.ordearly.ordearly.catalogo.dto.ProductoResponse;
import com.ordearly.ordearly.local.domain.Local;
import com.ordearly.ordearly.local.domain.LocalRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
public class ProductoService {
    private final ProductoRepository productoRepository;
    private final InventarioLocalRepository inventarioRepository;
    private final LocalRepository localRepository;

    public ProductoService(ProductoRepository productoRepository, InventarioLocalRepository inventarioRepository,
            LocalRepository localRepository) {
        this.productoRepository = productoRepository;
        this.inventarioRepository = inventarioRepository;
        this.localRepository = localRepository;
    }

    @Transactional(readOnly = true)
    public List<ProductoResponse> listarDisponibles(Local local, AreaProducto area) {
        return inventarioRepository.findByLocalIdAndProductoEmpresaIdAndDisponibleTrue(local.getId(),
                        local.getEmpresa().getId()).stream()
                .filter(inventario -> area == null || inventario.getProducto().getArea() == area)
                .map(inventario -> ProductoResponse.from(inventario.getProducto(), inventario)).toList();
    }

    @Transactional(readOnly = true)
    public List<ProductoResponse> listarTodos(Local local) {
        List<Producto> productos = productoRepository.findByEmpresaIdOrderByCategoriaAscNombreAsc(
                local.getEmpresa().getId());
        return productos.stream()
                .map(producto -> ProductoResponse.from(producto,
                        inventarioRepository.findByLocalIdAndProductoId(local.getId(), producto.getId()).orElse(null)))
                .toList();
    }

    @Transactional(readOnly = true)
    public ProductoResponse obtenerPorId(Local local, Long id) {
        Producto producto = buscarEntidad(local, id);
        return ProductoResponse.from(producto,
                inventarioRepository.findByLocalIdAndProductoId(local.getId(), id).orElse(null));
    }

    @Transactional
    public ProductoResponse crear(Local local, ProductoRequest request) {
        validarStockSegunArea(request.area(), request.stock());
        Producto producto = productoRepository.save(new Producto(local.getEmpresa(), request.nombre().trim(),
                request.categoria().trim(), request.area(), request.precioVenta(), request.cargoEnvase()));
        List<Local> locales = localRepository.findByEmpresaIdOrderByNombreAsc(local.getEmpresa().getId());
        List<InventarioLocal> inventarios = locales.stream().filter(Local::isActivo)
                .map(sucursal -> new InventarioLocal(sucursal, producto,
                        sucursal.getId().equals(local.getId()) ? request.stock() : null,
                        sucursal.getId().equals(local.getId())))
                .toList();
        List<InventarioLocal> guardados = inventarioRepository.saveAll(inventarios);
        InventarioLocal inventario = guardados.stream()
                .filter(item -> item.getLocal().getId().equals(local.getId())).findFirst().orElseThrow();
        return ProductoResponse.from(producto, inventario);
    }

    @Transactional
    public ProductoResponse actualizar(Local local, Long id, ProductoRequest request) {
        validarStockSegunArea(request.area(), request.stock());
        Producto producto = buscarEntidad(local, id);
        producto.setNombre(request.nombre().trim());
        producto.setCategoria(request.categoria().trim());
        producto.setArea(request.area());
        producto.setPrecioVenta(request.precioVenta());
        producto.setCargoEnvase(request.cargoEnvase());
        InventarioLocal inventario = inventarioRepository.findForUpdateByLocalIdAndProductoId(local.getId(), id)
                .orElseGet(() -> inventarioRepository.save(new InventarioLocal(local, producto, request.stock())));
        inventario.setStock(request.stock());
        return ProductoResponse.from(productoRepository.save(producto), inventarioRepository.save(inventario));
    }

    @Transactional
    public ProductoResponse ajustarStock(Local local, Long id, AjustarStockRequest request) {
        Producto producto = buscarEntidad(local, id);
        if (request.cantidad() == 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La cantidad del ajuste no puede ser cero");
        }
        if (producto.getArea() != AreaProducto.ESTANTE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El stock solo se ajusta en productos de ESTANTE");
        }
        InventarioLocal inventario = inventarioRepository.findForUpdateByLocalIdAndProductoId(local.getId(), id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Inicialice el stock de este producto para el local"));
        if (inventario.getStock() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El producto no tiene stock inicializado");
        }
        long nuevoStock = (long) inventario.getStock() + request.cantidad();
        if (nuevoStock < 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El stock no puede quedar negativo");
        }
        if (nuevoStock > Integer.MAX_VALUE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El stock supera el máximo permitido");
        }
        inventario.setStock((int) nuevoStock);
        return ProductoResponse.from(producto, inventarioRepository.save(inventario));
    }

    @Transactional
    public ProductoResponse cambiarEstado(Local local, Long id, CambiarEstadoProductoRequest request) {
        Producto producto = buscarEntidad(local, id);
        InventarioLocal inventario = inventarioRepository.findByLocalIdAndProductoId(local.getId(), id)
                .orElseGet(() -> new InventarioLocal(local, producto, null));
        inventario.setDisponible(request.disponible());
        return ProductoResponse.from(producto, inventarioRepository.save(inventario));
    }

    @Transactional
    public void descontarStock(Long productoId, Local local, int cantidad) {
        if (cantidad <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La cantidad debe ser mayor que cero");
        }
        Producto producto = buscarEntidad(local, productoId);
        InventarioLocal inventario = inventarioRepository.findForUpdateByLocalIdAndProductoId(local.getId(), productoId)
                .filter(InventarioLocal::isDisponible)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "El producto no está disponible en este local"));
        if (producto.getArea() == AreaProducto.ESTANTE) {
            if (inventario.getStock() == null || inventario.getStock() < cantidad) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Stock insuficiente en este local");
            }
            inventario.setStock(inventario.getStock() - cantidad);
            inventarioRepository.save(inventario);
        }
    }

    @Transactional
    public void reponerStock(Long productoId, Local local, int cantidad) {
        Producto producto = buscarEntidad(local, productoId);
        if (producto.getArea() != AreaProducto.ESTANTE) return;
        InventarioLocal inventario = inventarioRepository.findForUpdateByLocalIdAndProductoId(local.getId(), productoId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT,
                        "No existe inventario de este producto en el local"));
        if (inventario.getStock() != null) {
            inventario.setStock(Math.addExact(inventario.getStock(), cantidad));
            inventarioRepository.save(inventario);
        }
    }

    private Producto buscarEntidad(Local local, Long id) {
        return productoRepository.findByIdAndEmpresaId(id, local.getEmpresa().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado"));
    }

    private void validarStockSegunArea(AreaProducto area, Integer stock) {
        if (area == AreaProducto.ESTANTE && stock == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Los productos de ESTANTE requieren stock inicial");
        }
        if (area != AreaProducto.ESTANTE && stock != null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Solo los productos de ESTANTE manejan stock");
        }
    }
}

