package cl.guaumiau.ventas.dto;

import cl.guaumiau.ventas.model.EstadoBoleta;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record EstadoRequest(@Schema(example = "ENVIADA") @NotNull(message = "El estado es obligatorio") EstadoBoleta estado) {
}
