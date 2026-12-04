package com.ordearly.ordearly.caja.domain;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface JornadaCajaRepository extends JpaRepository<JornadaCaja, Long> {
    Optional<JornadaCaja> findFirstByEstadoOrderByFechaHoraAperturaDesc(EstadoJornada estado);
    boolean existsByEstado(EstadoJornada estado);
    List<JornadaCaja> findAllByOrderByFechaHoraAperturaDesc();
}
