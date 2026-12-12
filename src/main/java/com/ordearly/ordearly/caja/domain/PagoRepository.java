package com.ordearly.ordearly.caja.domain;

import org.springframework.data.repository.Repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.util.List;

public interface PagoRepository extends Repository<Pago, Long> {
    Pago save(Pago pago);
    Page<Pago> findByJornadaCajaIdOrderByFechaHoraDesc(Long jornadaCajaId, Pageable pageable);
    @Query("select coalesce(sum(pago.monto), 0) from Pago pago where pago.jornadaCaja.id = :jornadaId")
    BigDecimal totalPorJornada(@Param("jornadaId") Long jornadaId);
    @Query("select coalesce(sum(pago.monto), 0) from Pago pago where pago.jornadaCaja.id = :jornadaId and pago.metodoPago = :metodo")
    BigDecimal totalPorJornadaYMetodo(@Param("jornadaId") Long jornadaId,
            @Param("metodo") MetodoPagoCaja metodo);
    @Query("select pago.jornadaCaja.id, sum(pago.monto) from Pago pago where pago.jornadaCaja.id in :jornadaIds group by pago.jornadaCaja.id")
    List<Object[]> totalesPorJornadas(@Param("jornadaIds") List<Long> jornadaIds);
}
