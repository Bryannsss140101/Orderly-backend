package com.ordearly.ordearly.pedidos.domain;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {
    List<Pedido> findAllByOrderByCreadoEnDesc();
    List<Pedido> findByEstadoInOrderByCreadoEnAsc(List<EstadoPedido> estados);
    List<Pedido> findByEstadoOrderByCreadoEnDesc(EstadoPedido estado);
    boolean existsByMesaIdAndEstadoNotIn(Long mesaId, List<EstadoPedido> estadosFinales);
}
