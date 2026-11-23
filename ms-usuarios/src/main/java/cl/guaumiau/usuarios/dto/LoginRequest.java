package cl.guaumiau.usuarios.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @Schema(example = "admin@duoc.cl") @NotBlank(message = "Escribe tu correo") String correo,
        @Schema(example = "admin123") @NotBlank(message = "Escribe tu contraseña") String password) {
}
