package cl.guaumiau.ventas.client;

import cl.guaumiau.ventas.dto.ItemCompra;
import cl.guaumiau.ventas.exception.RecursoNoEncontradoException;
import cl.guaumiau.ventas.exception.ReglaNegocioException;
import cl.guaumiau.ventas.exception.ServicioNoDisponibleException;
import cl.guaumiau.ventas.security.JwtService;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

@Component
public class ProductosCliente {

    private static final String SIN_SERVICIO = "El servicio de productos no está disponible, intenta en unos minutos";

    private final RestClient restClient;
    private final JwtService jwtService;

    public ProductosCliente(@Value("${servicios.productos.url}") String url, JwtService jwtService) {
        this.restClient = RestClient.create(url);
        this.jwtService = jwtService;
    }

    public ProductoInfo obtener(Long id) {
        try {
            return restClient.get()
                    .uri("/api/v1/productos/{id}", id)
                    .retrieve()
                    .body(ProductoInfo.class);
        } catch (HttpClientErrorException.NotFound e) {
            throw new RecursoNoEncontradoException("El producto " + id + " ya no existe en la tienda");
        } catch (ResourceAccessException e) {
            throw new ServicioNoDisponibleException(SIN_SERVICIO);
        }
    }

    public void descontarStock(List<ItemCompra> items) {
        enviarStock("/api/v1/productos/stock/descontar", items);
    }

    public void reponerStock(List<ItemCompra> items) {
        enviarStock("/api/v1/productos/stock/reponer", items);
    }

    private void enviarStock(String ruta, List<ItemCompra> items) {
        try {
            restClient.post()
                    .uri(ruta)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwtService.tokenServicio())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("items", items))
                    .retrieve()
                    .toBodilessEntity();
        } catch (HttpClientErrorException.Conflict e) {
            throw new ReglaNegocioException(leerMensaje(e, "No hay stock suficiente para completar la compra"));
        } catch (HttpClientErrorException.NotFound e) {
            throw new RecursoNoEncontradoException(leerMensaje(e, "Uno de los productos ya no existe"));
        } catch (ResourceAccessException e) {
            throw new ServicioNoDisponibleException(SIN_SERVICIO);
        }
    }

    private String leerMensaje(HttpClientErrorException e, String porDefecto) {
        try {
            MensajeError error = e.getResponseBodyAs(MensajeError.class);
            return error != null && error.mensaje() != null ? error.mensaje() : porDefecto;
        } catch (RuntimeException otra) {
            return porDefecto;
        }
    }
}
