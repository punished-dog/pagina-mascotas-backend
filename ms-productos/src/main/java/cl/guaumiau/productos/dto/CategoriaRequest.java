package cl.guaumiau.productos.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoriaRequest(
        @Schema(example = "Snacks") @NotBlank(message = "El nombre es obligatorio") @Size(max = 50, message = "Máximo 50 caracteres") String nombre,
        @Schema(example = "Premios y galletas para perros y gatos.") @Size(max = 300, message = "Máximo 300 caracteres") String descripcion,
        @Schema(example = "/fotos/producto4.png") @Size(max = 200, message = "Máximo 200 caracteres") String imagen) {
}
