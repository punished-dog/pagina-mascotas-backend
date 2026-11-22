package cl.guaumiau.productos.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record ItemStock(
        @Schema(example = "1") @NotNull(message = "Falta el producto") Long productoId,
        @Schema(example = "2") @NotNull(message = "Falta la cantidad") @Min(value = 1, message = "La cantidad mínima es 1") Integer cantidad) {
}
