package com.ordearly.ordearly.pedidos.domain;

import com.ordearly.ordearly.catalogo.domain.Producto;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "detalle_pedidos", indexes = @Index(name = "idx_detalle_pedido", columnList = "pedido_id"))
public class DetallePedido {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pedido_id", nullable = false)
    private Pedido pedido;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "producto_id", nullable = false)
    private Producto producto;

    @Column(nullable = false)
    private Integer cantidad;

    @Column(nullable = false, columnDefinition = "boolean default false")
    private boolean paraLlevar = false;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal precioUnitario;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal cargoEnvaseUnitario;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal subtotal;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal cargoEnvaseTotal;

    @Column(length = 200)
    private String nota;

    protected DetallePedido() {
    }

    public DetallePedido(Producto producto, Integer cantidad, boolean paraLlevar,
            BigDecimal cargoEnvaseUnitario, String nota) {
        this.producto = producto;
        this.cantidad = cantidad;
        this.paraLlevar = paraLlevar;
        this.precioUnitario = producto.getPrecioVenta();
        this.cargoEnvaseUnitario = cargoEnvaseUnitario;
        this.subtotal = precioUnitario.multiply(BigDecimal.valueOf(cantidad));
        this.cargoEnvaseTotal = cargoEnvaseUnitario.multiply(BigDecimal.valueOf(cantidad));
        this.nota = nota;
    }

    public DetallePedido(Producto producto, Integer cantidad, BigDecimal cargoEnvaseUnitario, String nota) {
        this(producto, cantidad, false, cargoEnvaseUnitario, nota);
    }

    void setPedido(Pedido pedido) { this.pedido = pedido; }
    public Long getId() { return id; }
    public Pedido getPedido() { return pedido; }
    public Producto getProducto() { return producto; }
    public Integer getCantidad() { return cantidad; }
    public boolean isParaLlevar() { return paraLlevar; }
    public BigDecimal getPrecioUnitario() { return precioUnitario; }
    public BigDecimal getCargoEnvaseUnitario() { return cargoEnvaseUnitario; }
    public BigDecimal getSubtotal() { return subtotal; }
    public BigDecimal getCargoEnvaseTotal() { return cargoEnvaseTotal; }
    public String getNota() { return nota; }
}
