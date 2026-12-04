package com.ordearly.ordearly.usuario.application;

import com.ordearly.ordearly.usuario.domain.Rol;
import com.ordearly.ordearly.usuario.domain.Usuario;
import com.ordearly.ordearly.usuario.domain.UsuarioRepository;
import com.ordearly.ordearly.usuario.dto.CambiarEstadoUsuarioRequest;
import com.ordearly.ordearly.usuario.dto.UsuarioResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
public class UsuarioService {
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<UsuarioResponse> listar() {
        return usuarioRepository.findAll().stream().map(UsuarioResponse::from).toList();
    }

    public Usuario buscarPorUsername(String username) {
        return usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
    }

    public Usuario buscarPorId(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
    }

    public UsuarioResponse crearUsuario(String nombre, String username, String password, Rol rol) {
        String usernameNormalizado = username.trim();
        if (usuarioRepository.existsByUsername(usernameNormalizado)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El username ya está registrado");
        }
        Usuario usuario = new Usuario(nombre.trim(), usernameNormalizado, passwordEncoder.encode(password), rol);
        return UsuarioResponse.from(usuarioRepository.save(usuario));
    }

    public UsuarioResponse cambiarEstado(Long id, CambiarEstadoUsuarioRequest request) {
        Usuario usuario = buscarPorId(id);
        usuario.setActivo(request.activo());
        return UsuarioResponse.from(usuarioRepository.save(usuario));
    }
}
