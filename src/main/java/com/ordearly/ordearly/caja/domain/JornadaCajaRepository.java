package com.ordearly.ordearly.caja.domain;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.Optional;

public interface JornadaCajaRepository extends JpaRepository<JornadaCaja, Long> {
    Optional<JornadaCaja> findFirstByLocalIdAndEstadoOrderByFechaHoraAperturaDesc(Long localId, EstadoJornada estado);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select jornada from JornadaCaja jornada where jornada.local.id = :localId and jornada.estado = :estado order by jornada.fechaHoraApertura desc")
    Optional<JornadaCaja> findForUpdateByLocalIdAndEstado(@Param("localId") Long localId,
            @Param("estado") EstadoJornada estado);
    boolean existsByLocalIdAndEstado(Long localId, EstadoJornada estado);
    Page<JornadaCaja> findAllByLocalIdOrderByFechaHoraAperturaDesc(Long localId, Pageable pageable);
}
