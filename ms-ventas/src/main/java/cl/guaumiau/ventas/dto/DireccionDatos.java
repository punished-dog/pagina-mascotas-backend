package cl.guaumiau.ventas.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DireccionDatos(
        @Schema(example = "Calle Arturo Prat 88") @NotBlank(message = "La calle es obligatoria") @Size(max = 300, message = "Máximo 300 caracteres") String calle,
        @Schema(example = "") @Size(max = 50, message = "Máximo 50 caracteres") String departamento,
        @Schema(example = "Region de Valparaiso") @NotBlank(message = "La región es obligatoria") String region,
        @Schema(example = "Vina del Mar") @NotBlank(message = "La comuna es obligatoria") String comuna,
        @Schema(example = "Dejar en conserjeria") @Size(max = 300, message = "Máximo 300 caracteres") String indicaciones) {
}
