package com.ordearly.ordearly.caja.domain;

import org.springframework.data.repository.Repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.util.List;

public interface GastoCajaRepository extends Repository<GastoCaja, Long> {
    GastoCaja save(GastoCaja gasto);
    Page<GastoCaja> findByJornadaCajaIdOrderByFechaHoraDesc(Long jornadaCajaId, Pageable pageable);
    @Query("select coalesce(sum(gasto.monto), 0) from GastoCaja gasto where gasto.jornadaCaja.id = :jornadaId")
    BigDecimal totalPorJornada(@Param("jornadaId") Long jornadaId);
    @Query("select coalesce(sum(gasto.monto), 0) from GastoCaja gasto where gasto.jornadaCaja.id = :jornadaId and gasto.metodoPago = :metodo")
    BigDecimal totalPorJornadaYMetodo(@Param("jornadaId") Long jornadaId,
            @Param("metodo") MetodoGastoCaja metodo);
    @Query("select gasto.jornadaCaja.id, sum(gasto.monto) from GastoCaja gasto where gasto.jornadaCaja.id in :jornadaIds group by gasto.jornadaCaja.id")
    List<Object[]> totalesPorJornadas(@Param("jornadaIds") List<Long> jornadaIds);
}
