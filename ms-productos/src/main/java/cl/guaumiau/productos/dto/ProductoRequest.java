package cl.guaumiau.productos.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ProductoRequest(
        @Schema(example = "SN001") @NotBlank(message = "El código es obligatorio") @Size(min = 3, max = 20, message = "El código debe tener entre 3 y 20 caracteres") String codigo,
        @Schema(example = "Galletas para perro 500g") @NotBlank(message = "El nombre es obligatorio") @Size(max = 100, message = "Máximo 100 caracteres") String nombre,
        @Schema(example = "Galletas horneadas sabor carne.") @Size(max = 500, message = "Máximo 500 caracteres") String descripcion,
        @Schema(example = "4990") @NotNull(message = "El precio es obligatorio") @Min(value = 1, message = "El precio debe ser mayor a 0") Integer precio,
        @Schema(description = "Porcentaje de descuento entre 0 y 90", example = "10") Integer oferta,
        @Schema(example = "30") @NotNull(message = "El stock es obligatorio") @Min(value = 0, message = "El stock no puede ser negativo") Integer stock,
        @Schema(example = "5") @NotNull(message = "El stock crítico es obligatorio") @Min(value = 0, message = "El stock crítico no puede ser negativo") Integer stockCritico,
        @Schema(example = "/fotos/producto4.png") @Size(max = 200, message = "Máximo 200 caracteres") String imagen,
        @Schema(example = "2") @NotNull(message = "La categoría es obligatoria") Long categoriaId) {
}
