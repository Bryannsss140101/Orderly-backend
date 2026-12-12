package com.ordearly.ordearly.seguridad.application;

import com.ordearly.ordearly.empresa.domain.Empresa;
import com.ordearly.ordearly.empresa.domain.EmpresaRepository;
import com.ordearly.ordearly.local.domain.Local;
import com.ordearly.ordearly.local.domain.LocalRepository;
import com.ordearly.ordearly.seguridad.dto.AuthResponse;
import com.ordearly.ordearly.seguridad.dto.EmpresaRegistroRequest;
import com.ordearly.ordearly.seguridad.infrastructure.JwtService;
import com.ordearly.ordearly.usuario.domain.Rol;
import com.ordearly.ordearly.usuario.domain.Usuario;
import com.ordearly.ordearly.usuario.domain.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class OnboardingService {
    private final EmpresaRepository empresaRepository;
    private final LocalRepository localRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public OnboardingService(EmpresaRepository empresaRepository, LocalRepository localRepository,
            UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.empresaRepository = empresaRepository;
        this.localRepository = localRepository;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse registrar(EmpresaRegistroRequest request) {
        String username = request.username().trim();
        if (usuarioRepository.existsByUsername(username)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El username ya está registrado");
        }
        Empresa empresa = empresaRepository.save(new Empresa(request.empresa()));
        Local local = localRepository.save(new Local(empresa, request.local()));
        Usuario admin = usuarioRepository.save(new Usuario(empresa, null, request.nombre(), username,
                passwordEncoder.encode(request.password()), Rol.ADMIN));
        return new AuthResponse(jwtService.generateToken(admin), admin.getId(), admin.getUsername(),
                admin.getNombre(), admin.getRol().name(), empresa.getId(), local.getId());
    }
}
