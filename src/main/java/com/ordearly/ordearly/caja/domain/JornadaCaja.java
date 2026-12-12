package com.ordearly.ordearly.caja.domain;

import com.ordearly.ordearly.local.domain.Local;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "jornadas_caja", indexes = {
        @Index(name = "idx_jornadas_estado", columnList = "estado"),
        @Index(name = "idx_jornadas_apertura", columnList = "fecha_hora_apertura"),
        @Index(name = "idx_jornadas_local_estado", columnList = "local_id, estado")
})
public class JornadaCaja {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    private long version;

    @Column(name = "clave_jornada_abierta", unique = true)
    private String claveJornadaAbierta;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "local_id", nullable = false)
    private Local local;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(name = "monto_apertura", nullable = false, precision = 10, scale = 2)
    private BigDecimal montoApertura;

    @Column(name = "fecha_hora_apertura", nullable = false)
    private LocalDateTime fechaHoraApertura;

    @Column(name = "fecha_hora_cierre")
    private LocalDateTime fechaHoraCierre;

    @Column(name = "monto_contado", precision = 10, scale = 2)
    private BigDecimal montoContado;

    @Column(name = "descuadre", precision = 10, scale = 2)
    private BigDecimal descuadre;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoJornada estado;

    protected JornadaCaja() {
    }

    public JornadaCaja(LocalDate fecha, BigDecimal montoApertura, LocalDateTime fechaHoraApertura) {
        this(null, fecha, montoApertura, fechaHoraApertura);
    }

    public JornadaCaja(Local local, LocalDate fecha, BigDecimal montoApertura, LocalDateTime fechaHoraApertura) {
        this.local = local;
        this.fecha = fecha;
        this.montoApertura = montoApertura;
        this.fechaHoraApertura = fechaHoraApertura;
        this.estado = EstadoJornada.ABIERTA;
        this.claveJornadaAbierta = "CAJA_ABIERTA:" + local.getId();
    }

    public Long getId() { return id; }
    public Local getLocal() { return local; }
    public LocalDate getFecha() { return fecha; }
    public BigDecimal getMontoApertura() { return montoApertura; }
    public LocalDateTime getFechaHoraApertura() { return fechaHoraApertura; }
    public LocalDateTime getFechaHoraCierre() { return fechaHoraCierre; }
    public void setFechaHoraCierre(LocalDateTime fechaHoraCierre) { this.fechaHoraCierre = fechaHoraCierre; }
    public BigDecimal getMontoContado() { return montoContado; }
    public void setMontoContado(BigDecimal montoContado) { this.montoContado = montoContado; }
    public BigDecimal getDescuadre() { return descuadre; }
    public void setDescuadre(BigDecimal descuadre) { this.descuadre = descuadre; }
    public EstadoJornada getEstado() { return estado; }
    public void setEstado(EstadoJornada estado) {
        this.estado = estado;
        this.claveJornadaAbierta = estado == EstadoJornada.ABIERTA ? "CAJA_ABIERTA:" + local.getId() : null;
    }
}
