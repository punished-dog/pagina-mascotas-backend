package cl.guaumiau.productos.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cl.guaumiau.productos.dto.ItemStock;
import cl.guaumiau.productos.dto.ProductoRequest;
import cl.guaumiau.productos.exception.DatosInvalidosException;
import cl.guaumiau.productos.exception.ReglaNegocioException;
import cl.guaumiau.productos.model.Categoria;
import cl.guaumiau.productos.model.Producto;
import cl.guaumiau.productos.repository.ProductoRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ProductoServiceTest {

    @Mock
    private ProductoRepository productos;

    @Mock
    private CategoriaService categoriaService;

    private ProductoService productoService;

    @BeforeEach
    void preparar() {
        productoService = new ProductoService(productos, categoriaService);
    }

    @Test
    void noPermiteCrearUnProductoConCodigoRepetido() {
        when(productos.findByCodigoIgnoreCase("AL001")).thenReturn(Optional.of(producto(1L, 24990, 0, 20)));

        assertThrows(ReglaNegocioException.class, () -> productoService.crear(datos("AL001", 10)));
        verify(productos, never()).save(any());
    }

    @Test
    void noPermiteUnaOfertaQueDejeElPrecioIgualOMayor() {
        assertThrows(DatosInvalidosException.class, () -> productoService.crear(datos("SN001", 95)));
        assertThrows(DatosInvalidosException.class, () -> productoService.crear(datos("SN001", -5)));
        verify(productos, never()).save(any());
    }

    @Test
    void elPrecioFinalAplicaElPorcentajeDeOferta() {
        assertEquals(17991, producto(2L, 19990, 10, 15).precioFinal());
        assertEquals(2993, producto(4L, 3990, 25, 40).precioFinal());
        assertEquals(24990, producto(1L, 24990, 0, 20).precioFinal());
    }

    @Test
    void descontarStockEsTodoONada() {
        Producto conStock = producto(1L, 24990, 0, 20);
        Producto sinStock = producto(7L, 34990, 0, 3);
        when(productos.findById(1L)).thenReturn(Optional.of(conStock));
        when(productos.findById(7L)).thenReturn(Optional.of(sinStock));

        List<ItemStock> compra = List.of(new ItemStock(1L, 2), new ItemStock(7L, 5));

        assertThrows(ReglaNegocioException.class, () -> productoService.descontarStock(compra));
        assertEquals(20, conStock.getStock());
        assertEquals(3, sinStock.getStock());
        verify(productos, never()).saveAll(any());
    }

    @Test
    void descontarStockRestaLasCantidadesCuandoAlcanza() {
        Producto pelota = producto(4L, 3990, 25, 40);
        when(productos.findById(4L)).thenReturn(Optional.of(pelota));

        productoService.descontarStock(List.of(new ItemStock(4L, 2), new ItemStock(4L, 3)));

        assertEquals(35, pelota.getStock());
    }

    @Test
    void reponerStockDevuelveLasUnidades() {
        Producto pelota = producto(4L, 3990, 25, 35);
        when(productos.findById(4L)).thenReturn(Optional.of(pelota));

        productoService.reponerStock(List.of(new ItemStock(4L, 5)));

        assertEquals(40, pelota.getStock());
    }

    private ProductoRequest datos(String codigo, int oferta) {
        return new ProductoRequest(codigo, "Galletas", "", 4990, oferta, 10, 2, "/fotos/producto4.png", 1L);
    }

    private Producto producto(Long id, int precio, int oferta, int stock) {
        Categoria categoria = new Categoria();
        categoria.setId(1L);
        categoria.setNombre("Alimentos");
        Producto p = new Producto();
        p.setId(id);
        p.setCodigo("P" + id);
        p.setNombre("Producto " + id);
        p.setPrecio(precio);
        p.setOferta(oferta);
        p.setStock(stock);
        p.setStockCritico(2);
        p.setCategoria(categoria);
        return p;
    }
}
