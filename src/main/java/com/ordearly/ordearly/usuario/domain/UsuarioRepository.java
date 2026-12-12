package com.ordearly.ordearly.usuario.domain;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByUsername(String username);
    boolean existsByUsername(String username);
    Optional<Usuario> findByIdAndEmpresaId(Long id, Long empresaId);
    List<Usuario> findByEmpresaIdAndLocalIdOrderByNombreAsc(Long empresaId, Long localId);
}
