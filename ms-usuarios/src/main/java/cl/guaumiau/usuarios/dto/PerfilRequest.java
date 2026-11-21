package cl.guaumiau.usuarios.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record PerfilRequest(
        @Schema(example = "Camila") @NotBlank(message = "El nombre es obligatorio") @Size(max = 50, message = "Máximo 50 caracteres") String nombre,
        @Schema(example = "Diaz Munoz") @NotBlank(message = "Los apellidos son obligatorios") @Size(max = 100, message = "Máximo 100 caracteres") String apellidos,
        @Schema(description = "Si viene vacía no se cambia", example = "") @Size(max = 10, message = "La contraseña debe tener entre 4 y 10 caracteres") String password,
        @Schema(example = "Region de Valparaiso") @NotBlank(message = "La región es obligatoria") String region,
        @Schema(example = "Vina del Mar") @NotBlank(message = "La comuna es obligatoria") String comuna,
        @Schema(example = "Calle Arturo Prat 88") @NotBlank(message = "La dirección es obligatoria") @Size(max = 300, message = "Máximo 300 caracteres") String direccion,
        LocalDate fechaNacimiento) {
}
