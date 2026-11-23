package cl.guaumiau.usuarios.controller;

import cl.guaumiau.usuarios.dto.LoginRequest;
import cl.guaumiau.usuarios.dto.RefreshRequest;
import cl.guaumiau.usuarios.dto.RegistroRequest;
import cl.guaumiau.usuarios.dto.TokenResponse;
import cl.guaumiau.usuarios.dto.UsuarioResponse;
import cl.guaumiau.usuarios.security.UsuarioToken;
import cl.guaumiau.usuarios.service.AuthService;
import cl.guaumiau.usuarios.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Autenticación", description = "Inicio de sesión, registro y renovación de tokens")
public class AuthController {

    private final AuthService authService;
    private final UsuarioService usuarioService;

    public AuthController(AuthService authService, UsuarioService usuarioService) {
        this.authService = authService;
        this.usuarioService = usuarioService;
    }

    @PostMapping("/login")
    @Operation(summary = "Inicia sesión y entrega el access token y el refresh token (público)")
    public TokenResponse login(@Valid @RequestBody LoginRequest datos) {
        return authService.login(datos);
    }

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crea una cuenta de cliente y deja la sesión iniciada (público)")
    public TokenResponse registro(@Valid @RequestBody RegistroRequest datos) {
        return authService.registrar(datos);
    }

    @PostMapping("/refresh")
    @Operation(summary = "Entrega tokens nuevos usando el refresh token (público, no acepta access tokens)")
    public TokenResponse refresh(@Valid @RequestBody RefreshRequest datos) {
        return authService.renovar(datos.refreshToken());
    }

    @GetMapping("/me")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Devuelve los datos del usuario dueño del token (con sesión)")
    public UsuarioResponse me(@AuthenticationPrincipal UsuarioToken sesion) {
        return usuarioService.obtener(sesion.id());
    }
}
