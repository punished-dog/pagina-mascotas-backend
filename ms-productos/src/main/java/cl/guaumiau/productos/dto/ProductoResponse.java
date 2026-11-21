package cl.guaumiau.productos.dto;

import cl.guaumiau.productos.model.Producto;

public record ProductoResponse(
        Long id,
        String codigo,
        String nombre,
        String descripcion,
        Integer precio,
        Integer oferta,
        Integer precioFinal,
        Integer stock,
        Integer stockCritico,
        String imagen,
        Long categoriaId,
        String categoria) {

    public static ProductoResponse desde(Producto p) {
        return new ProductoResponse(p.getId(), p.getCodigo(), p.getNombre(), p.getDescripcion(), p.getPrecio(),
                p.getOferta(), p.precioFinal(), p.getStock(), p.getStockCritico(), p.getImagen(),
                p.getCategoria().getId(), p.getCategoria().getNombre());
    }
}
