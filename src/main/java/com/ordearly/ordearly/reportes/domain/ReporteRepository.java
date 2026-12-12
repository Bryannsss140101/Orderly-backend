package com.ordearly.ordearly.reportes.domain;

import com.ordearly.ordearly.pedidos.domain.Pedido;
import org.springframework.data.repository.Repository;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

public interface ReporteRepository extends Repository<Pedido, Long> {
    @Query("SELECT pago.metodoPago, COUNT(DISTINCT pago.pedido), COALESCE(SUM(pago.monto), 0) FROM Pago pago "
            + "WHERE pago.pedido.local.id = :localId "
            + "AND pago.pedido.estado = com.ordearly.ordearly.pedidos.domain.EstadoPedido.PAGADO "
            + "AND pago.pedido.creadoEn BETWEEN :inicio AND :fin GROUP BY pago.metodoPago")
    List<Object[]> obtenerVentasPorMetodoPago(@Param("localId") Long localId,
            @Param("inicio") LocalDateTime inicio, @Param("fin") LocalDateTime fin);

    @Query("SELECT COUNT(p), COALESCE(SUM(p.subtotalProductos), 0), COALESCE(SUM(p.totalEnvases), 0), "
            + "COALESCE(SUM(p.total), 0) FROM Pedido p "
            + "WHERE p.local.id = :localId "
            + "AND p.estado = com.ordearly.ordearly.pedidos.domain.EstadoPedido.PAGADO "
            + "AND p.creadoEn BETWEEN :inicio AND :fin")
    Object obtenerTotalesGenerales(@Param("localId") Long localId,
            @Param("inicio") LocalDateTime inicio, @Param("fin") LocalDateTime fin);

    @Query("SELECT COUNT(p), COALESCE(SUM(p.total), 0) FROM Pedido p "
            + "WHERE p.local.id = :localId "
            + "AND p.estado = com.ordearly.ordearly.pedidos.domain.EstadoPedido.CANCELADO "
            + "AND p.creadoEn BETWEEN :inicio AND :fin")
    Object obtenerTotalesCancelados(@Param("localId") Long localId,
            @Param("inicio") LocalDateTime inicio, @Param("fin") LocalDateTime fin);

    @Query("SELECT d.producto.id, d.producto.nombre, d.producto.area, SUM(d.cantidad), "
            + "COALESCE(SUM(d.subtotal), 0) FROM DetallePedido d "
            + "WHERE d.pedido.local.id = :localId "
            + "AND d.pedido.estado = com.ordearly.ordearly.pedidos.domain.EstadoPedido.PAGADO "
            + "AND d.pedido.creadoEn BETWEEN :inicio AND :fin "
            + "GROUP BY d.producto.id, d.producto.nombre, d.producto.area ORDER BY SUM(d.cantidad) DESC")
    Slice<Object[]> obtenerTopProductos(@Param("localId") Long localId,
            @Param("inicio") LocalDateTime inicio, @Param("fin") LocalDateTime fin, Pageable pageable);

    @Query("SELECT p.mozoUsername, COUNT(p), COALESCE(SUM(p.total), 0) FROM Pedido p "
            + "WHERE p.local.id = :localId "
            + "AND p.estado = com.ordearly.ordearly.pedidos.domain.EstadoPedido.PAGADO "
            + "AND p.creadoEn BETWEEN :inicio AND :fin "
            + "GROUP BY p.mozoUsername ORDER BY COALESCE(SUM(p.total), 0) DESC")
    List<Object[]> obtenerVentasPorMozo(@Param("localId") Long localId,
            @Param("inicio") LocalDateTime inicio, @Param("fin") LocalDateTime fin);

    @Query(value = "SELECT p FROM Pedido p "
            + "WHERE p.local.id = :localId "
            + "AND p.estado = com.ordearly.ordearly.pedidos.domain.EstadoPedido.CANCELADO "
            + "AND p.creadoEn BETWEEN :inicio AND :fin ORDER BY p.actualizadoEn DESC",
            countQuery = "SELECT COUNT(p) FROM Pedido p "
                    + "WHERE p.local.id = :localId "
                    + "AND p.estado = com.ordearly.ordearly.pedidos.domain.EstadoPedido.CANCELADO "
                    + "AND p.creadoEn BETWEEN :inicio AND :fin")
    Page<Pedido> listarCancelados(@Param("localId") Long localId, @Param("inicio") LocalDateTime inicio,
            @Param("fin") LocalDateTime fin, Pageable pageable);
}
