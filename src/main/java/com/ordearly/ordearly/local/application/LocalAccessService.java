package com.ordearly.ordearly.local.application;

import com.ordearly.ordearly.local.domain.Local;
import com.ordearly.ordearly.local.domain.LocalRepository;
import com.ordearly.ordearly.usuario.application.UsuarioService;
import com.ordearly.ordearly.usuario.domain.Rol;
import com.ordearly.ordearly.usuario.domain.Usuario;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class LocalAccessService {
    private final UsuarioService usuarioService;
    private final LocalRepository localRepository;

    public LocalAccessService(UsuarioService usuarioService, LocalRepository localRepository) {
        this.usuarioService = usuarioService;
        this.localRepository = localRepository;
    }

    @Transactional(readOnly = true)
    public Local exigirAcceso(String username, Long localId) {
        if (localId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Seleccione un local");
        }
        Usuario usuario = usuarioService.buscarPorUsername(username);
        Local local = localRepository.findById(localId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Local no encontrado"));
        if (!local.isActivo() || !local.getEmpresa().isActiva()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "El local no esta activo");
        }
        if (usuario.getRol() == Rol.ADMIN) {
            if (!local.getEmpresa().getId().equals(usuario.getEmpresa().getId())) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No tiene acceso a este local");
            }
        } else if (usuario.getLocal() == null || !usuario.getLocal().getId().equals(localId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No tiene acceso a este local");
        }
        return local;
    }

    @Transactional(readOnly = true)
    public Local exigirLocalAsignado(String username) {
        Usuario usuario = usuarioService.buscarPorUsername(username);
        if (usuario.getLocal() == null || !usuario.getLocal().isActivo()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "El usuario no tiene un local activo asignado");
        }
        return usuario.getLocal();
    }
}
