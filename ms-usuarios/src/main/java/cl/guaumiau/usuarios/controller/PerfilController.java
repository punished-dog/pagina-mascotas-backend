package cl.guaumiau.usuarios.controller;

import cl.guaumiau.usuarios.dto.PerfilRequest;
import cl.guaumiau.usuarios.dto.UsuarioResponse;
import cl.guaumiau.usuarios.security.UsuarioToken;
import cl.guaumiau.usuarios.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/perfil")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Perfil", description = "Datos de la cuenta que inició sesión")
public class PerfilController {

    private final UsuarioService usuarioService;

    public PerfilController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    @Operation(summary = "Muestra los datos propios (cualquier rol con sesión)")
    public UsuarioResponse ver(@AuthenticationPrincipal UsuarioToken sesion) {
        return usuarioService.obtener(sesion.id());
    }

    @PutMapping
    @Operation(summary = "Edita los datos propios; el run, el correo y el rol no se pueden cambiar aquí")
    public UsuarioResponse editar(@AuthenticationPrincipal UsuarioToken sesion, @Valid @RequestBody PerfilRequest datos) {
        return usuarioService.actualizarPerfil(sesion.id(), datos);
    }
}
