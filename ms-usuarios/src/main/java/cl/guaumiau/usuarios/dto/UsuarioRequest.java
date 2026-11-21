package cl.guaumiau.usuarios.dto;

import cl.guaumiau.usuarios.model.Rol;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record UsuarioRequest(
        @Schema(example = "123456785") @NotBlank(message = "El run es obligatorio") String run,
        @Schema(example = "Pedro") @NotBlank(message = "El nombre es obligatorio") @Size(max = 50, message = "Máximo 50 caracteres") String nombre,
        @Schema(example = "Gonzalez Rojas") @NotBlank(message = "Los apellidos son obligatorios") @Size(max = 100, message = "Máximo 100 caracteres") String apellidos,
        @Schema(example = "pedro@duoc.cl") @NotBlank(message = "El correo es obligatorio") @Email(message = "El correo no es válido") @Size(max = 100, message = "Máximo 100 caracteres") String correo,
        @Schema(description = "Obligatoria al crear. Al editar, si viene vacía no se cambia", example = "pedro123") @Size(max = 10, message = "La contraseña debe tener entre 4 y 10 caracteres") String password,
        @Schema(example = "VENDEDOR") @NotNull(message = "El rol es obligatorio") Rol rol,
        @Schema(example = "Region Metropolitana de Santiago") @NotBlank(message = "La región es obligatoria") String region,
        @Schema(example = "Maipu") @NotBlank(message = "La comuna es obligatoria") String comuna,
        @Schema(example = "Los Alerces 45") @NotBlank(message = "La dirección es obligatoria") @Size(max = 300, message = "Máximo 300 caracteres") String direccion,
        @Schema(example = "1999-08-02") LocalDate fechaNacimiento) {
}
