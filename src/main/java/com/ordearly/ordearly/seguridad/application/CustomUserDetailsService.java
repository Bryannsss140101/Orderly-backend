package com.ordearly.ordearly.seguridad.application;

import com.ordearly.ordearly.seguridad.domain.UsuarioUserDetails;
import com.ordearly.ordearly.usuario.application.UsuarioService;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CustomUserDetailsService implements UserDetailsService {
    private final UsuarioService usuarioService;

    public CustomUserDetailsService(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        try {
            return UsuarioUserDetails.from(usuarioService.buscarPorUsername(username));
        } catch (ResponseStatusException exception) {
            throw new UsernameNotFoundException("Usuario no encontrado", exception);
        }
    }
}
