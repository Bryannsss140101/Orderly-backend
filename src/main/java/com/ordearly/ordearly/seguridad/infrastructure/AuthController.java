package com.ordearly.ordearly.seguridad.infrastructure;

import com.ordearly.ordearly.seguridad.application.AuthService;
import com.ordearly.ordearly.seguridad.application.OnboardingService;
import com.ordearly.ordearly.seguridad.dto.AuthResponse;
import com.ordearly.ordearly.seguridad.dto.EmpresaRegistroRequest;
import com.ordearly.ordearly.seguridad.dto.LoginRequest;
import com.ordearly.ordearly.seguridad.dto.RegisterRequest;
import com.ordearly.ordearly.usuario.dto.UsuarioResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final AuthService authService;
    private final OnboardingService onboardingService;

    public AuthController(AuthService authService, OnboardingService onboardingService) {
        this.authService = authService;
        this.onboardingService = onboardingService;
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request.username(), request.password());
    }

    @PostMapping("/registro-empresa")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse registrarEmpresa(@Valid @RequestBody EmpresaRegistroRequest request) {
        return onboardingService.registrar(request);
    }

    @GetMapping("/me")
    public UsuarioResponse me(Authentication authentication) {
        return authService.me(authentication);
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse register(@Valid @RequestBody RegisterRequest request, Authentication authentication) {
        return authService.register(request, authentication.getName());
    }
}
