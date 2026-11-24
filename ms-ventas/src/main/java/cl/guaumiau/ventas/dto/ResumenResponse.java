package cl.guaumiau.ventas.dto;

import java.util.List;

public record ResumenResponse(
        long totalVendido,
        long cantidadBoletas,
        long ticketPromedio,
        long boletasAnuladas,
        List<ProductoVendido> masVendidos,
        List<VentaDia> ventasPorDia) {

    public record ProductoVendido(Long productoId, String nombre, long unidades, long ingresos) {
    }

    public record VentaDia(String dia, long total) {
    }
}
