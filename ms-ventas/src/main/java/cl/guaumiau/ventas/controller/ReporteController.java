package cl.guaumiau.ventas.controller;

import cl.guaumiau.ventas.dto.ResumenResponse;
import cl.guaumiau.ventas.service.ReporteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/reportes")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Reportes", description = "Resumen de ventas para el panel")
public class ReporteController {

    private final ReporteService reporteService;

    public ReporteController(ReporteService reporteService) {
        this.reporteService = reporteService;
    }

    @GetMapping("/resumen")
    @Operation(summary = "Total vendido, cantidad de boletas, ticket promedio, más vendidos y ventas por día; no cuenta las anuladas (ADMIN)")
    public ResumenResponse resumen() {
        return reporteService.resumen();
    }
}
