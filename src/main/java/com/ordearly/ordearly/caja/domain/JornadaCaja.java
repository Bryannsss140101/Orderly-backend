package com.ordearly.ordearly.caja.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "jornadas_caja")
public class JornadaCaja {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(name = "monto_apertura", nullable = false, precision = 10, scale = 2)
    private BigDecimal montoApertura;

    @Column(name = "fecha_hora_apertura", nullable = false)
    private LocalDateTime fechaHoraApertura;

    @Column(name = "fecha_hora_cierre")
    private LocalDateTime fechaHoraCierre;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoJornada estado;

    @OneToMany(mappedBy = "jornadaCaja")
    private List<Pago> pagos = new ArrayList<>();

    @OneToMany(mappedBy = "jornadaCaja", cascade = CascadeType.ALL)
    private List<GastoCaja> gastos = new ArrayList<>();

    protected JornadaCaja() {
    }

    public JornadaCaja(LocalDate fecha, BigDecimal montoApertura, LocalDateTime fechaHoraApertura) {
        this.fecha = fecha;
        this.montoApertura = montoApertura;
        this.fechaHoraApertura = fechaHoraApertura;
        this.estado = EstadoJornada.ABIERTA;
    }

    public void agregarPago(Pago pago) {
        pagos.add(pago);
    }

    public void agregarGasto(GastoCaja gasto) {
        gastos.add(gasto);
    }

    public Long getId() { return id; }
    public LocalDate getFecha() { return fecha; }
    public BigDecimal getMontoApertura() { return montoApertura; }
    public LocalDateTime getFechaHoraApertura() { return fechaHoraApertura; }
    public LocalDateTime getFechaHoraCierre() { return fechaHoraCierre; }
    public void setFechaHoraCierre(LocalDateTime fechaHoraCierre) { this.fechaHoraCierre = fechaHoraCierre; }
    public EstadoJornada getEstado() { return estado; }
    public void setEstado(EstadoJornada estado) { this.estado = estado; }
    public List<Pago> getPagos() { return pagos; }
    public List<GastoCaja> getGastos() { return gastos; }
}
