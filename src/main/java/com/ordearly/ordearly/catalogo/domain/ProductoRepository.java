package com.ordearly.ordearly.catalogo.domain;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ProductoRepository extends JpaRepository<Producto, Long> {
    List<Producto> findByDisponibleTrue();

    List<Producto> findByDisponibleTrueAndArea(AreaProducto area);
}
