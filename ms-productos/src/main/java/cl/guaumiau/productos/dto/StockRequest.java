package cl.guaumiau.productos.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record StockRequest(@NotEmpty(message = "La lista de productos está vacía") List<@Valid ItemStock> items) {
}
