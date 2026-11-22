package cl.guaumiau.ventas.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ProductoInfo(Long id, String nombre, String imagen, Integer precioFinal, Integer stock) {
}
