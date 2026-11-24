package cl.guaumiau.productos.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cl.guaumiau.productos.dto.CategoriaRequest;
import cl.guaumiau.productos.exception.ReglaNegocioException;
import cl.guaumiau.productos.model.Categoria;
import cl.guaumiau.productos.repository.CategoriaRepository;
import cl.guaumiau.productos.repository.ProductoRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CategoriaServiceTest {

    @Mock
    private CategoriaRepository categorias;

    @Mock
    private ProductoRepository productos;

    private CategoriaService categoriaService;

    @BeforeEach
    void preparar() {
        categoriaService = new CategoriaService(categorias, productos);
    }

    @Test
    void noSePuedeEliminarUnaCategoriaConProductos() {
        when(categorias.findById(1L)).thenReturn(Optional.of(categoria(1L, "Alimentos")));
        when(productos.existsByCategoriaId(1L)).thenReturn(true);

        assertThrows(ReglaNegocioException.class, () -> categoriaService.eliminar(1L));
        verify(categorias, never()).delete(any());
    }

    @Test
    void seEliminaUnaCategoriaVacia() {
        Categoria vacia = categoria(5L, "Snacks");
        when(categorias.findById(5L)).thenReturn(Optional.of(vacia));
        when(productos.existsByCategoriaId(5L)).thenReturn(false);

        categoriaService.eliminar(5L);

        verify(categorias).delete(vacia);
    }

    @Test
    void elNombreDeLaCategoriaNoSeRepite() {
        when(categorias.findByNombreIgnoreCase("alimentos")).thenReturn(Optional.of(categoria(1L, "Alimentos")));

        assertThrows(ReglaNegocioException.class,
                () -> categoriaService.crear(new CategoriaRequest("alimentos", "", "")));
    }

    private Categoria categoria(Long id, String nombre) {
        Categoria c = new Categoria();
        c.setId(id);
        c.setNombre(nombre);
        return c;
    }
}
