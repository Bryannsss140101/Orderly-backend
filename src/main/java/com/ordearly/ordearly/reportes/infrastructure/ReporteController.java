package com.ordearly.ordearly.reportes.infrastructure;

import com.ordearly.ordearly.reportes.application.ReporteService;
import com.ordearly.ordearly.reportes.dto.PedidoAnuladoResponse;
import com.ordearly.ordearly.reportes.dto.ResumenCajaResponse;
import com.ordearly.ordearly.reportes.dto.TopProductoResponse;
import com.ordearly.ordearly.reportes.dto.VentasMozoResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/reportes")
@PreAuthorize("hasRole('ADMIN')")
public class ReporteController {
    private final ReporteService reporteService;

    public ReporteController(ReporteService reporteService) {
        this.reporteService = reporteService;
    }

    @GetMapping("/caja")
    public ResumenCajaResponse obtenerResumenCaja(@RequestParam(required = false) LocalDate desde,
            @RequestParam(required = false) LocalDate hasta) {
        return reporteService.obtenerResumenCaja(desde, hasta);
    }

    @GetMapping("/top-productos")
    public List<TopProductoResponse> obtenerTopProductos(@RequestParam(required = false) LocalDate desde,
            @RequestParam(required = false) LocalDate hasta,
            @RequestParam(defaultValue = "10") int limite) {
        return reporteService.obtenerTopProductos(desde, hasta, limite);
    }

    @GetMapping("/mozos")
    public List<VentasMozoResponse> obtenerVentasPorMozo(@RequestParam(required = false) LocalDate desde,
            @RequestParam(required = false) LocalDate hasta) {
        return reporteService.obtenerVentasPorMozo(desde, hasta);
    }

    @GetMapping("/anulados")
    public List<PedidoAnuladoResponse> obtenerPedidosAnulados(@RequestParam(required = false) LocalDate desde,
            @RequestParam(required = false) LocalDate hasta) {
        return reporteService.obtenerPedidosAnulados(desde, hasta);
    }
}
