package cl.guaumiau.productos.controller;

import cl.guaumiau.productos.dto.StockRequest;
import cl.guaumiau.productos.service.ProductoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/productos/stock")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Stock (interno)", description = "Solo los usa ms-ventas con su token de servicio")
public class StockController {

    private final ProductoService productoService;

    public StockController(ProductoService productoService) {
        this.productoService = productoService;
    }

    @PostMapping("/descontar")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Descuenta el stock de una compra: si un producto no alcanza, no se descuenta ninguno (interno)")
    public void descontar(@Valid @RequestBody StockRequest datos) {
        productoService.descontarStock(datos.items());
    }

    @PostMapping("/reponer")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Devuelve el stock cuando se anula una boleta (interno)")
    public void reponer(@Valid @RequestBody StockRequest datos) {
        productoService.reponerStock(datos.items());
    }
}
