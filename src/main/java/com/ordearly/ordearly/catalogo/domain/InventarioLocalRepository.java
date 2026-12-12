package com.ordearly.ordearly.catalogo.domain;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface InventarioLocalRepository extends JpaRepository<InventarioLocal, Long> {
    List<InventarioLocal> findByLocalIdAndProductoEmpresaIdAndDisponibleTrue(Long localId, Long empresaId);
    List<InventarioLocal> findByLocalIdAndProductoEmpresaId(Long localId, Long empresaId);
    Optional<InventarioLocal> findByLocalIdAndProductoId(Long localId, Long productoId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select inventario from InventarioLocal inventario where inventario.local.id = :localId and inventario.producto.id = :productoId")
    Optional<InventarioLocal> findForUpdateByLocalIdAndProductoId(@Param("localId") Long localId,
            @Param("productoId") Long productoId);
}
