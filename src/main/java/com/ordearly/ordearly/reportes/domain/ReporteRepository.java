package com.ordearly.ordearly.reportes.domain;

import com.ordearly.ordearly.pedidos.domain.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

public interface ReporteRepository extends JpaRepository<Pedido, Long> {
    @Query("SELECT p.metodoPago, COUNT(p), COALESCE(SUM(p.total), 0) FROM Pedido p "
            + "WHERE p.estado = com.ordearly.ordearly.pedidos.domain.EstadoPedido.PAGADO "
            + "AND p.creadoEn BETWEEN :inicio AND :fin GROUP BY p.metodoPago")
    List<Object[]> obtenerVentasPorMetodoPago(@Param("inicio") LocalDateTime inicio,
            @Param("fin") LocalDateTime fin);

    @Query("SELECT COUNT(p), COALESCE(SUM(p.subtotalProductos), 0), COALESCE(SUM(p.totalEnvases), 0), "
            + "COALESCE(SUM(p.total), 0) FROM Pedido p "
            + "WHERE p.estado = com.ordearly.ordearly.pedidos.domain.EstadoPedido.PAGADO "
            + "AND p.creadoEn BETWEEN :inicio AND :fin")
    Object obtenerTotalesGenerales(@Param("inicio") LocalDateTime inicio, @Param("fin") LocalDateTime fin);

    @Query("SELECT COUNT(p), COALESCE(SUM(p.total), 0) FROM Pedido p "
            + "WHERE p.estado = com.ordearly.ordearly.pedidos.domain.EstadoPedido.ANULADO "
            + "AND p.creadoEn BETWEEN :inicio AND :fin")
    Object obtenerTotalesAnulados(@Param("inicio") LocalDateTime inicio, @Param("fin") LocalDateTime fin);

    @Query("SELECT d.producto.id, d.producto.nombre, d.producto.area, SUM(d.cantidad), "
            + "COALESCE(SUM(d.subtotal), 0) FROM DetallePedido d "
            + "WHERE d.pedido.estado = com.ordearly.ordearly.pedidos.domain.EstadoPedido.PAGADO "
            + "AND d.pedido.creadoEn BETWEEN :inicio AND :fin "
            + "GROUP BY d.producto.id, d.producto.nombre, d.producto.area ORDER BY SUM(d.cantidad) DESC")
    List<Object[]> obtenerTopProductos(@Param("inicio") LocalDateTime inicio, @Param("fin") LocalDateTime fin);

    @Query("SELECT p.mozoUsername, COUNT(p), COALESCE(SUM(p.total), 0) FROM Pedido p "
            + "WHERE p.estado = com.ordearly.ordearly.pedidos.domain.EstadoPedido.PAGADO "
            + "AND p.creadoEn BETWEEN :inicio AND :fin "
            + "GROUP BY p.mozoUsername ORDER BY COALESCE(SUM(p.total), 0) DESC")
    List<Object[]> obtenerVentasPorMozo(@Param("inicio") LocalDateTime inicio,
            @Param("fin") LocalDateTime fin);

    @Query("SELECT p FROM Pedido p "
            + "WHERE p.estado = com.ordearly.ordearly.pedidos.domain.EstadoPedido.ANULADO "
            + "AND p.creadoEn BETWEEN :inicio AND :fin ORDER BY p.actualizadoEn DESC")
    List<Pedido> listarAnulados(@Param("inicio") LocalDateTime inicio, @Param("fin") LocalDateTime fin);
}
