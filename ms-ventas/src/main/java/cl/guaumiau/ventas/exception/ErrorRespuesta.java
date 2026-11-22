package cl.guaumiau.ventas.exception;

import java.util.Map;

public record ErrorRespuesta(int codigo, String mensaje, Map<String, String> errores) {
}
