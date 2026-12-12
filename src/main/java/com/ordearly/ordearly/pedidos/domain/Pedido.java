package com.ordearly.ordearly.pedidos.domain;

import com.ordearly.ordearly.mesa.domain.Mesa;
import com.ordearly.ordearly.local.domain.Local;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.hibernate.annotations.BatchSize;

@Entity
@Table(name = "pedidos", indexes = {
        @Index(name = "idx_pedidos_estado", columnList = "estado"),
        @Index(name = "idx_pedidos_mesa", columnList = "mesa_id"),
        @Index(name = "idx_pedidos_creado", columnList = "creado_en"),
        @Index(name = "idx_pedidos_estado_creado", columnList = "estado, creado_en"),
        @Index(name = "idx_pedidos_local_estado_creado", columnList = "local_id, estado, creado_en")
})
public class Pedido {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    private long version;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoPedido tipo;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false)
    private EstadoPedido estado;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "local_id", nullable = false)
    private Local local;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mesa_id")
    private Mesa mesa;

    @Column(nullable = false, length = 100)
    private String mozoUsername;

    @Column(length = 120)
    private String clienteNombre;

    @Column(length = 300)
    private String observaciones;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal subtotalProductos = BigDecimal.ZERO;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal totalEnvases = BigDecimal.ZERO;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal total = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    private MetodoPago metodoPago;

    @Column(nullable = false)
    private LocalDateTime creadoEn;

    @Column(nullable = false)
    private LocalDateTime actualizadoEn;

    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true)
    @BatchSize(size = 50)
    private List<DetallePedido> detalles = new ArrayList<>();

    protected Pedido() {
    }

    public Pedido(TipoPedido tipo, Mesa mesa, String mozoUsername, String clienteNombre, String observaciones) {
        this(null, tipo, mesa, mozoUsername, clienteNombre, observaciones);
    }

    public Pedido(Local local, TipoPedido tipo, Mesa mesa, String mozoUsername, String clienteNombre, String observaciones) {
        this.local = local;
        this.tipo = tipo;
        this.mesa = mesa;
        this.mozoUsername = mozoUsername;
        this.clienteNombre = clienteNombre;
        this.observaciones = observaciones;
        this.estado = EstadoPedido.PENDIENTE;
        this.creadoEn = LocalDateTime.now();
        this.actualizadoEn = this.creadoEn;
    }

    public void agregarDetalle(DetallePedido detalle) {
        detalles.add(detalle);
        detalle.setPedido(this);
    }

    public void recalcularTotales() {
        subtotalProductos = detalles.stream().map(DetallePedido::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        totalEnvases = detalles.stream().map(DetallePedido::getCargoEnvaseTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        total = subtotalProductos.add(totalEnvases);
    }

    public Long getId() {
        return id;
    }

    public TipoPedido getTipo() {
        return tipo;
    }

    public EstadoPedido getEstado() {
        return estado;
    }

    public void setEstado(EstadoPedido estado) {
        this.estado = estado;
    }

    public Mesa getMesa() {
        return mesa;
    }

    public Local getLocal() { return local; }

    public String getMozoUsername() {
        return mozoUsername;
    }

    public String getClienteNombre() {
        return clienteNombre;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public BigDecimal getSubtotalProductos() {
        return subtotalProductos;
    }

    public BigDecimal getTotalEnvases() {
        return totalEnvases;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public MetodoPago getMetodoPago() {
        return metodoPago;
    }

    public void setMetodoPago(MetodoPago metodoPago) {
        this.metodoPago = metodoPago;
    }

    public LocalDateTime getCreadoEn() {
        return creadoEn;
    }

    public LocalDateTime getActualizadoEn() {
        return actualizadoEn;
    }

    public void setActualizadoEn(LocalDateTime actualizadoEn) {
        this.actualizadoEn = actualizadoEn;
    }

    public List<DetallePedido> getDetalles() {
        return detalles;
    }
}
