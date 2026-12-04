package com.ordearly.ordearly.caja.domain;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface GastoCajaRepository extends JpaRepository<GastoCaja, Long> {
    List<GastoCaja> findByJornadaCajaIdOrderByFechaHoraDesc(Long jornadaCajaId);
}
