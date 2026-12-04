package com.ordearly.ordearly.caja.infrastructure;

import com.ordearly.ordearly.caja.application.CajaService;
import com.ordearly.ordearly.caja.dto.AbrirJornadaRequest;
import com.ordearly.ordearly.caja.dto.JornadaCajaResponse;
import com.ordearly.ordearly.caja.dto.RegistrarGastoRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/caja")
public class CajaController {
    private final CajaService cajaService;

    public CajaController(CajaService cajaService) {
        this.cajaService = cajaService;
    }

    @PostMapping("/abrir")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public JornadaCajaResponse abrirJornada(@Valid @RequestBody AbrirJornadaRequest request) {
        return cajaService.abrirJornada(request);
    }

    @GetMapping("/actual")
    @PreAuthorize("hasAnyRole('ADMIN', 'MOZO')")
    public JornadaCajaResponse obtenerJornadaActual() {
        return cajaService.obtenerJornadaActual();
    }

    @GetMapping("/historial")
    @PreAuthorize("hasRole('ADMIN')")
    public List<JornadaCajaResponse> listarJornadas() {
        return cajaService.listarJornadas();
    }

    @PostMapping("/gastos")
    @PreAuthorize("hasRole('ADMIN')")
    public JornadaCajaResponse registrarGasto(@Valid @RequestBody RegistrarGastoRequest request) {
        return cajaService.registrarGasto(request);
    }

    @PostMapping("/cerrar")
    @PreAuthorize("hasRole('ADMIN')")
    public JornadaCajaResponse cerrarJornada() {
        return cajaService.cerrarJornada();
    }
}
