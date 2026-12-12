package com.ordearly.ordearly.local.infrastructure;

import com.ordearly.ordearly.local.application.LocalService;
import com.ordearly.ordearly.local.dto.LocalRequest;
import com.ordearly.ordearly.local.dto.LocalResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/locales")
@PreAuthorize("hasRole('ADMIN')")
public class LocalController {
    private final LocalService localService;

    public LocalController(LocalService localService) {
        this.localService = localService;
    }

    @GetMapping
    public List<LocalResponse> listar(Authentication authentication) {
        return localService.listar(authentication.getName());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LocalResponse crear(Authentication authentication, @Valid @RequestBody LocalRequest request) {
        return localService.crear(authentication.getName(), request);
    }

    @PutMapping("/{id}")
    public LocalResponse actualizar(Authentication authentication, @PathVariable Long id,
            @Valid @RequestBody LocalRequest request) {
        return localService.actualizar(authentication.getName(), id, request);
    }
}
