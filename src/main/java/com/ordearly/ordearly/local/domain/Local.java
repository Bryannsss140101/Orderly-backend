package com.ordearly.ordearly.local.domain;

import com.ordearly.ordearly.empresa.domain.Empresa;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "locales", uniqueConstraints = @UniqueConstraint(name = "uk_local_empresa_nombre", columnNames = {"empresa_id", "nombre"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Local {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "empresa_id", nullable = false)
    private Empresa empresa;

    @Column(nullable = false, length = 120)
    private String nombre;

    @Column(nullable = false)
    private boolean activo = true;

    public Local(Empresa empresa, String nombre) {
        this.empresa = empresa;
        this.nombre = nombre.trim();
    }

    public void renombrar(String nombre) {
        this.nombre = nombre.trim();
    }

    public void cambiarEstado(boolean activo) {
        this.activo = activo;
    }
}
