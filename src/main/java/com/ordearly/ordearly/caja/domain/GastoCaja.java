package com.ordearly.ordearly.caja.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "gastos_caja", indexes = {
        @Index(name = "idx_gastos_jornada_fecha", columnList = "jornada_caja_id, fecha_hora"),
        @Index(name = "idx_gastos_metodo_fecha", columnList = "metodo_pago, fecha_hora")
})
public class GastoCaja {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "jornada_caja_id", nullable = false)
    private JornadaCaja jornadaCaja;

    @Column(nullable = false, length = 200)
    private String concepto;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal monto;

    @Enumerated(EnumType.STRING)
    @Column(name = "metodo_pago", nullable = false)
    private MetodoGastoCaja metodoPago;

    @Column(name = "fecha_hora", nullable = false)
    private LocalDateTime fechaHora;

    protected GastoCaja() {
    }

    public GastoCaja(JornadaCaja jornadaCaja, String concepto, BigDecimal monto,
            MetodoGastoCaja metodoPago, LocalDateTime fechaHora) {
        this.jornadaCaja = jornadaCaja;
        this.concepto = concepto;
        this.monto = monto;
        this.metodoPago = metodoPago;
        this.fechaHora = fechaHora;
    }

    public Long getId() { return id; }
    public JornadaCaja getJornadaCaja() { return jornadaCaja; }
    public String getConcepto() { return concepto; }
    public BigDecimal getMonto() { return monto; }
    public MetodoGastoCaja getMetodoPago() { return metodoPago; }
    public LocalDateTime getFechaHora() { return fechaHora; }
}
