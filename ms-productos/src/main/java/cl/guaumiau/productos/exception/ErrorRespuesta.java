package cl.guaumiau.productos.exception;

import java.util.Map;

public record ErrorRespuesta(int codigo, String mensaje, Map<String, String> errores) {
}
