package cl.guaumiau.productos.dto;

import cl.guaumiau.productos.model.Categoria;

public record CategoriaResponse(Long id, String nombre, String descripcion, String imagen) {

    public static CategoriaResponse desde(Categoria c) {
        return new CategoriaResponse(c.getId(), c.getNombre(), c.getDescripcion(), c.getImagen());
    }
}
