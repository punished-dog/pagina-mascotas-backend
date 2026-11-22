package cl.guaumiau.ventas.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record MensajeError(String mensaje) {
}
