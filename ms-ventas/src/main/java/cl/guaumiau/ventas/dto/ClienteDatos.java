package cl.guaumiau.ventas.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ClienteDatos(
        @Schema(example = "Camila") @NotBlank(message = "El nombre es obligatorio") @Size(max = 50, message = "Máximo 50 caracteres") String nombre,
        @Schema(example = "Diaz Munoz") @NotBlank(message = "Los apellidos son obligatorios") @Size(max = 100, message = "Máximo 100 caracteres") String apellidos,
        @Schema(example = "camila@gmail.com") @NotBlank(message = "El correo es obligatorio") @Email(message = "El correo no es válido") String correo) {
}
