package com.ordearly.ordearly.catalogo.application;

import com.ordearly.ordearly.catalogo.domain.AreaProducto;
import com.ordearly.ordearly.catalogo.domain.Producto;
import com.ordearly.ordearly.catalogo.domain.ProductoRepository;
import com.ordearly.ordearly.catalogo.dto.AjustarStockRequest;
import com.ordearly.ordearly.catalogo.dto.CambiarEstadoProductoRequest;
import com.ordearly.ordearly.catalogo.dto.ProductoRequest;
import com.ordearly.ordearly.catalogo.dto.ProductoResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.Optional;

@Service
public class ProductoService {
    private final ProductoRepository productoRepository;

    public ProductoService(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }

    @Transactional(readOnly = true)
    public List<ProductoResponse> listarDisponibles(Optional<AreaProducto> area) {
        List<Producto> productos = area.map(productoRepository::findByDisponibleTrueAndArea)
                .orElseGet(productoRepository::findByDisponibleTrue);
        return productos.stream().map(ProductoResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<ProductoResponse> listarTodos() {
        return productoRepository.findAll().stream().map(ProductoResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ProductoResponse obtenerPorId(Long id) {
        return ProductoResponse.from(buscarEntidad(id));
    }

    @Transactional
    public ProductoResponse crear(ProductoRequest request) {
        validarStockSegunArea(request.area(), request.stock());
        Producto producto = new Producto(request.nombre().trim(), request.categoria().trim(), request.area(),
                request.precioVenta(), request.cargoEnvase(), request.stock());
        return ProductoResponse.from(productoRepository.save(producto));
    }

    @Transactional
    public ProductoResponse actualizar(Long id, ProductoRequest request) {
        validarStockSegunArea(request.area(), request.stock());
        Producto producto = buscarEntidad(id);
        producto.setNombre(request.nombre().trim());
        producto.setCategoria(request.categoria().trim());
        producto.setArea(request.area());
        producto.setPrecioVenta(request.precioVenta());
        producto.setCargoEnvase(request.cargoEnvase());
        producto.setStock(request.stock());
        return ProductoResponse.from(productoRepository.save(producto));
    }

    @Transactional
    public ProductoResponse ajustarStock(Long id, AjustarStockRequest request) {
        Producto producto = buscarEntidad(id);
        if (request.cantidad() == 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La cantidad del ajuste no puede ser cero");
        }
        if (producto.getArea() != AreaProducto.ESTANTE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El stock solo se ajusta en productos de ESTANTE");
        }
        if (producto.getStock() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El producto no tiene stock inicializado");
        }
        long nuevoStock = (long) producto.getStock() + request.cantidad();
        if (nuevoStock < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El stock no puede quedar negativo");
        }
        if (nuevoStock > Integer.MAX_VALUE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El stock supera el máximo permitido");
        }
        producto.setStock((int) nuevoStock);
        return ProductoResponse.from(productoRepository.save(producto));
    }

    @Transactional
    public ProductoResponse cambiarEstado(Long id, CambiarEstadoProductoRequest request) {
        Producto producto = buscarEntidad(id);
        producto.setDisponible(request.disponible());
        return ProductoResponse.from(productoRepository.save(producto));
    }

    private Producto buscarEntidad(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado"));
    }

    private void validarStockSegunArea(AreaProducto area, Integer stock) {
        if (area == AreaProducto.ESTANTE && stock == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Los productos de ESTANTE requieren stock inicial");
        }
        if (area != AreaProducto.ESTANTE && stock != null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Solo los productos de ESTANTE manejan stock");
        }
    }

    @Transactional
    public void descontarStock(Long productoId, int cantidad) {
        if (cantidad <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La cantidad debe ser mayor que cero");
        }

        Producto producto = buscarEntidad(productoId);
        if (!producto.isDisponible()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El producto no está disponible");
        }

        if (producto.getArea() == AreaProducto.ESTANTE) {
            if (producto.getStock() == null || producto.getStock() < cantidad) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Stock insuficiente");
            }
            producto.setStock(producto.getStock() - cantidad);
            productoRepository.save(producto);
        }
    }
}
