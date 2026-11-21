package cl.guaumiau.productos.service;

import cl.guaumiau.productos.dto.CategoriaRequest;
import cl.guaumiau.productos.dto.CategoriaResponse;
import cl.guaumiau.productos.exception.RecursoNoEncontradoException;
import cl.guaumiau.productos.exception.ReglaNegocioException;
import cl.guaumiau.productos.model.Categoria;
import cl.guaumiau.productos.repository.CategoriaRepository;
import cl.guaumiau.productos.repository.ProductoRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CategoriaService {

    private final CategoriaRepository categorias;
    private final ProductoRepository productos;

    public CategoriaService(CategoriaRepository categorias, ProductoRepository productos) {
        this.categorias = categorias;
        this.productos = productos;
    }

    public List<CategoriaResponse> listar() {
        return categorias.findAll().stream().map(CategoriaResponse::desde).toList();
    }

    public CategoriaResponse obtener(Long id) {
        return CategoriaResponse.desde(buscar(id));
    }

    @Transactional
    public CategoriaResponse crear(CategoriaRequest datos) {
        validarNombreUnico(datos.nombre(), null);
        Categoria categoria = new Categoria();
        copiar(categoria, datos);
        return CategoriaResponse.desde(categorias.save(categoria));
    }

    @Transactional
    public CategoriaResponse actualizar(Long id, CategoriaRequest datos) {
        Categoria categoria = buscar(id);
        validarNombreUnico(datos.nombre(), id);
        copiar(categoria, datos);
        return CategoriaResponse.desde(categorias.save(categoria));
    }

    @Transactional
    public void eliminar(Long id) {
        Categoria categoria = buscar(id);
        if (productos.existsByCategoriaId(id)) {
            throw new ReglaNegocioException("No se puede eliminar la categoría " + categoria.getNombre()
                    + " porque tiene productos asociados");
        }
        categorias.delete(categoria);
    }

    public Categoria buscar(Long id) {
        return categorias.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe una categoría con id " + id));
    }

    private void validarNombreUnico(String nombre, Long idActual) {
        categorias.findByNombreIgnoreCase(nombre.trim())
                .filter(otra -> !otra.getId().equals(idActual))
                .ifPresent(otra -> {
                    throw new ReglaNegocioException("Ya existe una categoría llamada " + otra.getNombre());
                });
    }

    private void copiar(Categoria categoria, CategoriaRequest datos) {
        categoria.setNombre(datos.nombre().trim());
        categoria.setDescripcion(datos.descripcion());
        categoria.setImagen(datos.imagen());
    }
}
