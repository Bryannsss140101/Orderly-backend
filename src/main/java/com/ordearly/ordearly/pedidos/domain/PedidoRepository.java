package com.ordearly.ordearly.pedidos.domain;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {
    boolean existsByMozoUsername(String mozoUsername);
    Page<Pedido> findAllByLocalIdOrderByCreadoEnDesc(Long localId, Pageable pageable);
    Page<Pedido> findByLocalIdAndEstadoOrderByCreadoEnDesc(Long localId, EstadoPedido estado, Pageable pageable);
    @EntityGraph(attributePaths = {"mesa", "detalles", "detalles.producto"})
    List<Pedido> findByLocalIdAndEstadoOrderByCreadoEnAsc(Long localId, EstadoPedido estado);
    @EntityGraph(attributePaths = {"mesa", "detalles", "detalles.producto"})
    Optional<Pedido> findDetailedByIdAndLocalId(Long id, Long localId);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @EntityGraph(attributePaths = {"mesa", "detalles", "detalles.producto"})
    @Query("select p from Pedido p where p.id = :id and p.local.id = :localId")
    Optional<Pedido> findForUpdateByIdAndLocalId(@Param("id") Long id, @Param("localId") Long localId);
    boolean existsByMesaIdAndEstadoNotIn(Long mesaId, List<EstadoPedido> estadosFinales);
    @Modifying
    @Query("update Pedido p set p.mesa = null where p.mesa.id = :mesaId")
    int desvincularMesa(@Param("mesaId") Long mesaId);
    @EntityGraph(attributePaths = {"mesa", "detalles", "detalles.producto"})
    Optional<Pedido> findFirstByMesaIdAndLocalIdAndEstadoNotInOrderByCreadoEnDesc(Long mesaId, Long localId,
            List<EstadoPedido> estadosFinales);
}
