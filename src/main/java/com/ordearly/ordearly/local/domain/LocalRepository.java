package com.ordearly.ordearly.local.domain;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface LocalRepository extends JpaRepository<Local, Long> {
    List<Local> findByEmpresaIdOrderByNombreAsc(Long empresaId);
    Optional<Local> findByIdAndEmpresaId(Long id, Long empresaId);
    boolean existsByEmpresaIdAndNombreIgnoreCase(Long empresaId, String nombre);
    long countByEmpresaIdAndActivoTrue(Long empresaId);
}
