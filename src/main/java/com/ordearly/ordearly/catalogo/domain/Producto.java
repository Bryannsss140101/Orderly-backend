package com.ordearly.ordearly.catalogo.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;

@Entity
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Producto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false)
    private String categoria;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AreaProducto area;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal precioVenta;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal cargoEnvase = BigDecimal.ZERO.setScale(2);

    private Integer stock;

    @Column(nullable = false)
    private boolean disponible = true;

    public Producto(String nombre, String categoria, AreaProducto area, BigDecimal precioVenta, BigDecimal cargoEnvase,
            Integer stock) {
        this.nombre = nombre;
        this.categoria = categoria;
        this.area = area;
        this.precioVenta = precioVenta;
        this.cargoEnvase = cargoEnvase;
        this.stock = stock;
    }
}
