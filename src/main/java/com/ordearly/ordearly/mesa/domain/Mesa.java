package com.ordearly.ordearly.mesa.domain;

import com.ordearly.ordearly.local.domain.Local;
import jakarta.persistence.*;
import org.hibernate.annotations.BatchSize;

@Entity
@Table(name = "mesas", uniqueConstraints = @UniqueConstraint(name = "uk_mesa_local_numero", columnNames = {"local_id", "numero"}), indexes = @Index(name = "idx_mesas_local_estado_numero", columnList = "local_id, estado, numero"))
@BatchSize(size = 50)
public class Mesa {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    private long version;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "local_id", nullable = false)
    private Local local;

    @Column(nullable = false)
    private Integer numero;

    @Column(nullable = false)
    private Integer capacidad;

    @Column(nullable = false, length = 60)
    private String zona;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoMesa estado;

    protected Mesa() {
    }

    public Mesa(Integer numero, Integer capacidad, String zona) {
        this.numero = numero;
        this.capacidad = capacidad;
        this.zona = zona;
        this.estado = EstadoMesa.LIBRE;
    }

    public Mesa(Local local, Integer numero, Integer capacidad, String zona) {
        this.local = local;
        this.numero = numero;
        this.capacidad = capacidad;
        this.zona = zona;
        this.estado = EstadoMesa.LIBRE;
    }

    public Long getId() { return id; }
    public Local getLocal() { return local; }
    public Integer getNumero() { return numero; }
    public void setNumero(Integer numero) { this.numero = numero; }
    public Integer getCapacidad() { return capacidad; }
    public void setCapacidad(Integer capacidad) { this.capacidad = capacidad; }
    public String getZona() { return zona; }
    public void setZona(String zona) { this.zona = zona; }
    public EstadoMesa getEstado() { return estado; }
    public void setEstado(EstadoMesa estado) { this.estado = estado; }
}
