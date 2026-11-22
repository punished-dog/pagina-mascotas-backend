package cl.guaumiau.ventas.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record ItemCompra(
        @Schema(example = "4") @NotNull(message = "Falta el producto") Long productoId,
        @Schema(example = "2") @NotNull(message = "Falta la cantidad") @Min(value = 1, message = "La cantidad mínima es 1") @Max(value = 99, message = "La cantidad máxima es 99") Integer cantidad) {
}
