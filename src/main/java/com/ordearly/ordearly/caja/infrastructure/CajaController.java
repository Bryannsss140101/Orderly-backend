package com.ordearly.ordearly.caja.infrastructure;

import com.ordearly.ordearly.caja.application.CajaService;
import com.ordearly.ordearly.caja.dto.AbrirJornadaRequest;
import com.ordearly.ordearly.caja.dto.CerrarJornadaRequest;
import com.ordearly.ordearly.caja.dto.JornadaCajaResponse;
import com.ordearly.ordearly.caja.dto.PagoResponse;
import com.ordearly.ordearly.caja.dto.GastoCajaResponse;
import com.ordearly.ordearly.caja.dto.RegistrarGastoRequest;
import com.ordearly.ordearly.local.application.LocalAccessService;
import com.ordearly.ordearly.local.domain.Local;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/caja")
public class CajaController {
    private final CajaService cajaService;
    private final LocalAccessService localAccessService;

    public CajaController(CajaService cajaService, LocalAccessService localAccessService) {
        this.cajaService = cajaService;
        this.localAccessService = localAccessService;
    }

    private Local local(Authentication auth, Long localId) {
        return localAccessService.exigirAcceso(auth.getName(), localId);
    }

    @PostMapping("/abrir")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN', 'MOZO')")
    public JornadaCajaResponse abrirJornada(Authentication auth, @RequestHeader("X-Local-Id") Long localId,
            @Valid @RequestBody AbrirJornadaRequest request) {
        return cajaService.abrirJornada(local(auth, localId), request);
    }

    @GetMapping("/actual")
    @PreAuthorize("hasAnyRole('ADMIN', 'MOZO')")
    public JornadaCajaResponse obtenerJornadaActual(Authentication auth,
            @RequestHeader("X-Local-Id") Long localId) {
        return cajaService.obtenerJornadaActual(local(auth, localId));
    }

    @GetMapping("/historial")
    @PreAuthorize("hasRole('ADMIN')")
    public Page<JornadaCajaResponse> listarJornadas(Authentication auth,
            @RequestHeader("X-Local-Id") Long localId,
            @PageableDefault(size = 25, sort = "fechaHoraApertura", direction = Sort.Direction.DESC) Pageable pageable) {
        return cajaService.listarJornadas(local(auth, localId), pageable);
    }

    @GetMapping("/actual/pagos")
    @PreAuthorize("hasAnyRole('ADMIN', 'MOZO')")
    public Page<PagoResponse> listarPagosActuales(Authentication auth, @RequestHeader("X-Local-Id") Long localId,
            @PageableDefault(size = 50, sort = "fechaHora", direction = Sort.Direction.DESC) Pageable pageable) {
        return cajaService.listarPagosActuales(local(auth, localId), pageable);
    }

    @GetMapping("/actual/gastos")
    @PreAuthorize("hasAnyRole('ADMIN', 'MOZO')")
    public Page<GastoCajaResponse> listarGastosActuales(Authentication auth, @RequestHeader("X-Local-Id") Long localId,
            @PageableDefault(size = 50, sort = "fechaHora", direction = Sort.Direction.DESC) Pageable pageable) {
        return cajaService.listarGastosActuales(local(auth, localId), pageable);
    }

    @PostMapping("/gastos")
    @PreAuthorize("hasAnyRole('ADMIN', 'MOZO')")
    public JornadaCajaResponse registrarGasto(Authentication auth, @RequestHeader("X-Local-Id") Long localId,
            @Valid @RequestBody RegistrarGastoRequest request) {
        return cajaService.registrarGasto(local(auth, localId), request);
    }

    @PostMapping("/cerrar")
    @PreAuthorize("hasRole('ADMIN')")
    public JornadaCajaResponse cerrarJornada(Authentication auth, @RequestHeader("X-Local-Id") Long localId,
            @Valid @RequestBody CerrarJornadaRequest request) {
        return cajaService.cerrarJornada(local(auth, localId), request);
    }
}
