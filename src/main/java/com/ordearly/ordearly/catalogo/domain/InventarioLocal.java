package com.ordearly.ordearly.catalogo.domain;

import com.ordearly.ordearly.local.domain.Local;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "inventarios_locales", uniqueConstraints = @UniqueConstraint(name = "uk_inventario_local_producto", columnNames = {"local_id", "producto_id"}))
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class InventarioLocal {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    private long version;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "local_id", nullable = false)
    private Local local;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "producto_id", nullable = false)
    private Producto producto;

    private Integer stock;

    @Column(nullable = false)
    private boolean disponible = true;

    public InventarioLocal(Local local, Producto producto, Integer stock) {
        this(local, producto, stock, true);
    }

    public InventarioLocal(Local local, Producto producto, Integer stock, boolean disponible) {
        this.local = local;
        this.producto = producto;
        this.stock = stock;
        this.disponible = disponible;
    }
}
