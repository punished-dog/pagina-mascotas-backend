package cl.guaumiau.ventas.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record BoletaRequest(
        @NotNull(message = "Faltan los datos del cliente") @Valid ClienteDatos cliente,
        @NotNull(message = "Falta la dirección de entrega") @Valid DireccionDatos direccion,
        @NotEmpty(message = "El carrito está vacío") List<@Valid ItemCompra> items,
        @Schema(example = "GUAUMIAU10") String cupon) {
}
