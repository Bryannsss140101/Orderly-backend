package com.ordearly.ordearly.seguridad.application;

import com.ordearly.ordearly.seguridad.dto.AuthResponse;
import com.ordearly.ordearly.seguridad.dto.RegisterRequest;
import com.ordearly.ordearly.seguridad.infrastructure.JwtService;
import com.ordearly.ordearly.usuario.application.UsuarioService;
import com.ordearly.ordearly.usuario.domain.Usuario;
import com.ordearly.ordearly.usuario.dto.UsuarioResponse;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final AuthenticationManager authenticationManager;
    private final UsuarioService usuarioService;
    private final JwtService jwtService;

    public AuthService(AuthenticationManager authenticationManager, UsuarioService usuarioService,
            JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.usuarioService = usuarioService;
        this.jwtService = jwtService;
    }

    public AuthResponse login(String username, String password) {
        Usuario usuario;
        try {
            usuario = usuarioService.buscarPorUsername(username);
        } catch (org.springframework.web.server.ResponseStatusException exception) {
            throw new BadCredentialsException("Credenciales inválidas");
        }
        if (!usuario.isActivo())
            throw new BadCredentialsException("Credenciales inválidas");
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(username, password));
        return new AuthResponse(jwtService.generateToken(usuario), usuario.getId(), usuario.getUsername(),
                usuario.getNombre(), usuario.getRol().name());
    }

    public UsuarioResponse me(Authentication authentication) {
        Usuario usuario = usuarioService.buscarPorUsername(authentication.getName());
        if (!usuario.isActivo())
            throw new BadCredentialsException("Usuario inactivo o inexistente");
        return UsuarioResponse.from(usuario);
    }

    public UsuarioResponse register(RegisterRequest request) {
        return usuarioService.crearUsuario(request.nombre(), request.username(), request.password(), request.rol());
    }
}
