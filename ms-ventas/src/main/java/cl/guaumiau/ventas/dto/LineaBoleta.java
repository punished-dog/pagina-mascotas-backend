package cl.guaumiau.ventas.dto;

import cl.guaumiau.ventas.model.DetalleBoleta;

public record LineaBoleta(Long id, String nombre, String imagen, Integer precio, Integer cantidad, Integer subtotal) {

    public static LineaBoleta desde(DetalleBoleta d) {
        return new LineaBoleta(d.getProductoId(), d.getNombreProducto(), d.getImagen(), d.getPrecioUnitario(),
                d.getCantidad(), d.getSubtotal());
    }
}
