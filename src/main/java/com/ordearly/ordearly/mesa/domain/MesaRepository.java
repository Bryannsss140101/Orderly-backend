package com.ordearly.ordearly.mesa.domain;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MesaRepository extends JpaRepository<Mesa, Long> {
    boolean existsByNumero(Integer numero);

    boolean existsByNumeroAndIdNot(Integer numero, Long id);

    List<Mesa> findByEstadoNotOrderByNumeroAsc(EstadoMesa estado);

    List<Mesa> findByEstadoOrderByNumeroAsc(EstadoMesa estado);

    List<Mesa> findAllByOrderByNumeroAsc();
}
