package com.ordearly.ordearly.mesa.domain;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface MesaRepository extends JpaRepository<Mesa, Long> {
    boolean existsByLocalIdAndNumero(Long localId, Integer numero);
    boolean existsByLocalIdAndNumeroAndIdNot(Long localId, Integer numero, Long id);
    List<Mesa> findByLocalIdAndEstadoOrderByNumeroAsc(Long localId, EstadoMesa estado);
    List<Mesa> findByLocalIdOrderByNumeroAsc(Long localId);
    Optional<Mesa> findByIdAndLocalId(Long id, Long localId);
}
