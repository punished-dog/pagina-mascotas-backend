package cl.guaumiau.usuarios.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record RegistroRequest(
        @Schema(example = "19000015K") @NotBlank(message = "El run es obligatorio") String run,
        @Schema(example = "Juan") @NotBlank(message = "El nombre es obligatorio") @Size(max = 50, message = "Máximo 50 caracteres") String nombre,
        @Schema(example = "Perez Soto") @NotBlank(message = "Los apellidos son obligatorios") @Size(max = 100, message = "Máximo 100 caracteres") String apellidos,
        @Schema(example = "juan@gmail.com") @NotBlank(message = "El correo es obligatorio") @Email(message = "El correo no es válido") @Size(max = 100, message = "Máximo 100 caracteres") String correo,
        @Schema(example = "juan123") @NotBlank(message = "La contraseña es obligatoria") @Size(min = 4, max = 10, message = "La contraseña debe tener entre 4 y 10 caracteres") String password,
        @Schema(example = "Region Metropolitana de Santiago") @NotBlank(message = "La región es obligatoria") String region,
        @Schema(example = "Puente Alto") @NotBlank(message = "La comuna es obligatoria") String comuna,
        @Schema(example = "Av. Concha y Toro 123") @NotBlank(message = "La dirección es obligatoria") @Size(max = 300, message = "Máximo 300 caracteres") String direccion,
        @Schema(example = "2000-05-10") LocalDate fechaNacimiento,
        @Schema(description = "Se ignora: el registro siempre crea un CLIENTE", example = "ADMIN") String rol) {
}
