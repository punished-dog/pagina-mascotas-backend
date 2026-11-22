package cl.guaumiau.ventas.controller;

import cl.guaumiau.ventas.dto.BoletaRequest;
import cl.guaumiau.ventas.dto.BoletaResponse;
import cl.guaumiau.ventas.dto.EstadoRequest;
import cl.guaumiau.ventas.security.UsuarioToken;
import cl.guaumiau.ventas.service.BoletaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/boletas")
@Tag(name = "Boletas", description = "Compras de la tienda y su detalle")
public class BoletaController {

    private final BoletaService boletaService;

    public BoletaController(BoletaService boletaService) {
        this.boletaService = boletaService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Registra una compra; el precio y el total los calcula el backend (público, si hay sesión se asocia al usuario)")
    public BoletaResponse crear(@Valid @RequestBody BoletaRequest datos, @AuthenticationPrincipal UsuarioToken sesion) {
        return boletaService.crear(datos, sesion);
    }

    @GetMapping("/mias")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Compras del usuario que inició sesión (con sesión)")
    public List<BoletaResponse> mias(@AuthenticationPrincipal UsuarioToken sesion) {
        return boletaService.deUsuario(sesion.id());
    }

    @GetMapping
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Lista todas las boletas, de la más nueva a la más antigua (ADMIN y VENDEDOR)")
    public List<BoletaResponse> listar() {
        return boletaService.listar();
    }

    @GetMapping("/{id}")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Detalle de una boleta (ADMIN y VENDEDOR, o el cliente dueño de la compra)")
    public BoletaResponse obtener(@PathVariable Long id, @AuthenticationPrincipal UsuarioToken sesion) {
        return boletaService.obtener(id, sesion);
    }

    @GetMapping("/usuario/{usuarioId}")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Historial de compras de un usuario (ADMIN)")
    public List<BoletaResponse> deUsuario(@PathVariable Long usuarioId) {
        return boletaService.deUsuario(usuarioId);
    }

    @PatchMapping("/{id}/estado")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Cambia el estado a ENVIADA, ENTREGADA o ANULADA; al anular se devuelve el stock (ADMIN)")
    public BoletaResponse cambiarEstado(@PathVariable Long id, @Valid @RequestBody EstadoRequest datos) {
        return boletaService.cambiarEstado(id, datos.estado());
    }
}
