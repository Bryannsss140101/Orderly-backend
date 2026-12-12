package com.ordearly.ordearly.usuario.application;

import com.ordearly.ordearly.local.domain.Local;
import com.ordearly.ordearly.local.domain.LocalRepository;
import com.ordearly.ordearly.pedidos.domain.PedidoRepository;
import com.ordearly.ordearly.usuario.domain.Rol;
import com.ordearly.ordearly.usuario.domain.Usuario;
import com.ordearly.ordearly.usuario.domain.UsuarioRepository;
import com.ordearly.ordearly.usuario.dto.CambiarEstadoUsuarioRequest;
import com.ordearly.ordearly.usuario.dto.UsuarioResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
public class UsuarioService {
    private final UsuarioRepository usuarioRepository;
    private final LocalRepository localRepository;
    private final PasswordEncoder passwordEncoder;
    private final PedidoRepository pedidoRepository;

    public UsuarioService(UsuarioRepository usuarioRepository, LocalRepository localRepository,
            PasswordEncoder passwordEncoder, PedidoRepository pedidoRepository) {
        this.usuarioRepository = usuarioRepository;
        this.localRepository = localRepository;
        this.passwordEncoder = passwordEncoder;
        this.pedidoRepository = pedidoRepository;
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar(String usernameAdmin, Long localId) {
        Usuario admin = buscarPorUsername(usernameAdmin);
        if (admin.getRol() != Rol.ADMIN) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Solo un administrador puede listar usuarios");
        }
        Long empresaId = admin.getEmpresa().getId();
        localRepository.findByIdAndEmpresaId(localId, empresaId).filter(Local::isActivo)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "El local seleccionado no pertenece a la empresa o está inactivo"));
        return usuarioRepository.findByEmpresaIdAndLocalIdOrderByNombreAsc(empresaId, localId).stream()
                .map(UsuarioResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public Usuario buscarPorUsername(String username) {
        return usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
    }

    @Transactional(readOnly = true)
    public Usuario buscarPorId(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
    }

    @Transactional
    public UsuarioResponse crearUsuario(String usernameAdmin, String nombre, String username, String password,
            Rol rol, Long localId) {
        Usuario admin = buscarPorUsername(usernameAdmin);
        if (admin.getRol() != Rol.ADMIN) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Solo un administrador puede crear usuarios");
        }
        if (rol != Rol.MOZO && rol != Rol.CHEF) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Solo se pueden crear usuarios Mozo o Chef desde la empresa");
        }
        String usernameNormalizado = username.trim();
        if (usuarioRepository.existsByUsername(usernameNormalizado)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El username ya está registrado");
        }
        Local local = localRepository.findByIdAndEmpresaId(localId, admin.getEmpresa().getId())
                .filter(Local::isActivo)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "El local seleccionado no pertenece a la empresa o está inactivo"));
        Usuario usuario = new Usuario(admin.getEmpresa(), local, nombre.trim(), usernameNormalizado,
                passwordEncoder.encode(password), rol);
        return UsuarioResponse.from(usuarioRepository.save(usuario));
    }

    @Transactional
    public void eliminar(String usernameAdmin, Long id) {
        Usuario admin = buscarPorUsername(usernameAdmin);
        Usuario usuario = usuarioRepository.findByIdAndEmpresaId(id, admin.getEmpresa().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
        if (usuario.getRol() == Rol.ADMIN) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No se puede eliminar otro administrador");
        }
        if (usuario.isActivo()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Desactive la cuenta antes de eliminarla");
        }
        if (pedidoRepository.existsByMozoUsername(usuario.getUsername())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "No se puede eliminar porque tiene pedidos asociados. Mantenga la cuenta desactivada para conservar el historial");
        }
        usuarioRepository.delete(usuario);
    }
    @Transactional
    public UsuarioResponse cambiarEstado(String usernameAdmin, Long id, CambiarEstadoUsuarioRequest request) {
        Usuario admin = buscarPorUsername(usernameAdmin);
        Usuario usuario = usuarioRepository.findByIdAndEmpresaId(id, admin.getEmpresa().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
        if (usuario.getRol() == Rol.ADMIN) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No se puede modificar otro administrador");
        }
        usuario.setActivo(request.activo());
        return UsuarioResponse.from(usuarioRepository.save(usuario));
    }
}
