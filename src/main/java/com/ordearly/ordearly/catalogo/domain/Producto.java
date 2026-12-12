package com.ordearly.ordearly.catalogo.domain;

import com.ordearly.ordearly.empresa.domain.Empresa;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.BatchSize;
import java.math.BigDecimal;

@Entity
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@BatchSize(size = 50)
public class Producto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    private long version;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "empresa_id", nullable = false)
    private Empresa empresa;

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

    public Producto(Empresa empresa, String nombre, String categoria, AreaProducto area, BigDecimal precioVenta,
            BigDecimal cargoEnvase) {
        this.empresa = empresa;
        this.nombre = nombre;
        this.categoria = categoria;
        this.area = area;
        this.precioVenta = precioVenta;
        this.cargoEnvase = cargoEnvase;
    }
}
