package com.ordearly.ordearly.reportes.infrastructure;

import com.ordearly.ordearly.local.application.LocalAccessService;
import com.ordearly.ordearly.local.domain.Local;
import com.ordearly.ordearly.reportes.application.ReporteService;
import com.ordearly.ordearly.reportes.dto.PedidoCanceladoResponse;
import com.ordearly.ordearly.reportes.dto.ResumenCajaResponse;
import com.ordearly.ordearly.reportes.dto.TopProductoResponse;
import com.ordearly.ordearly.reportes.dto.VentasMozoResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/reportes")
@PreAuthorize("hasRole('ADMIN')")
public class ReporteController {
    private final ReporteService reporteService;
    private final LocalAccessService localAccessService;

    public ReporteController(ReporteService reporteService, LocalAccessService localAccessService) {
        this.reporteService = reporteService;
        this.localAccessService = localAccessService;
    }

    private Local local(Authentication auth, Long localId) {
        return localAccessService.exigirAcceso(auth.getName(), localId);
    }

    @GetMapping("/caja")
    public ResumenCajaResponse obtenerResumenCaja(Authentication auth, @RequestHeader("X-Local-Id") Long localId,
            @RequestParam(required = false) LocalDate desde, @RequestParam(required = false) LocalDate hasta) {
        return reporteService.obtenerResumenCaja(local(auth, localId), desde, hasta);
    }

    @GetMapping("/top-productos")
    public List<TopProductoResponse> obtenerTopProductos(Authentication auth,
            @RequestHeader("X-Local-Id") Long localId, @RequestParam(required = false) LocalDate desde,
            @RequestParam(required = false) LocalDate hasta, @RequestParam(defaultValue = "10") int limite) {
        return reporteService.obtenerTopProductos(local(auth, localId), desde, hasta, limite);
    }

    @GetMapping("/mozos")
    public List<VentasMozoResponse> obtenerVentasPorMozo(Authentication auth,
            @RequestHeader("X-Local-Id") Long localId, @RequestParam(required = false) LocalDate desde,
            @RequestParam(required = false) LocalDate hasta) {
        return reporteService.obtenerVentasPorMozo(local(auth, localId), desde, hasta);
    }

    @GetMapping("/cancelados")
    public Page<PedidoCanceladoResponse> obtenerPedidosCancelados(Authentication auth,
            @RequestHeader("X-Local-Id") Long localId, @RequestParam(required = false) LocalDate desde,
            @RequestParam(required = false) LocalDate hasta,
            @PageableDefault(size = 25, sort = "actualizadoEn", direction = Sort.Direction.DESC) Pageable pageable) {
        return reporteService.obtenerPedidosCancelados(local(auth, localId), desde, hasta, pageable);
    }
}
