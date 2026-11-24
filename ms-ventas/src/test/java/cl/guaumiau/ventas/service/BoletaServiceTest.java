package cl.guaumiau.ventas.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cl.guaumiau.ventas.client.ProductoInfo;
import cl.guaumiau.ventas.client.ProductosCliente;
import cl.guaumiau.ventas.dto.BoletaRequest;
import cl.guaumiau.ventas.dto.BoletaResponse;
import cl.guaumiau.ventas.dto.ClienteDatos;
import cl.guaumiau.ventas.dto.DireccionDatos;
import cl.guaumiau.ventas.dto.ItemCompra;
import cl.guaumiau.ventas.exception.AccesoDenegadoException;
import cl.guaumiau.ventas.exception.DatosInvalidosException;
import cl.guaumiau.ventas.exception.ReglaNegocioException;
import cl.guaumiau.ventas.exception.ServicioNoDisponibleException;
import cl.guaumiau.ventas.model.Boleta;
import cl.guaumiau.ventas.model.DetalleBoleta;
import cl.guaumiau.ventas.model.EstadoBoleta;
import cl.guaumiau.ventas.repository.BoletaRepository;
import cl.guaumiau.ventas.security.UsuarioToken;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BoletaServiceTest {

    @Mock
    private BoletaRepository boletas;

    @Mock
    private ProductosCliente productos;

    private BoletaService boletaService;

    @BeforeEach
    void preparar() {
        boletaService = new BoletaService(boletas, productos);
    }

    @Test
    void laCompraCalculaElTotalConElPrecioDeOfertaQueEntregaMsProductos() {
        when(productos.obtener(4L)).thenReturn(new ProductoInfo(4L, "Pelota de goma resistente", "/fotos/producto4.png", 2993, 40));
        when(boletas.saveAndFlush(any(Boleta.class))).thenAnswer(i -> i.getArgument(0));

        BoletaResponse boleta = boletaService.crear(compra("", new ItemCompra(4L, 2)), new UsuarioToken(3L, "camila@gmail.com", "CLIENTE"));

        assertEquals(5986, boleta.subtotal());
        assertEquals(3990, boleta.despacho());
        assertEquals(9976, boleta.total());
        assertEquals(3L, boleta.usuarioId());
        assertEquals("PAGADA", boleta.estado());
    }

    @Test
    void elCuponYElDespachoGratisSeAplicanEnElBackend() {
        when(productos.obtener(7L)).thenReturn(new ProductoInfo(7L, "Rascador para gato", "", 34990, 3));
        when(boletas.saveAndFlush(any(Boleta.class))).thenAnswer(i -> i.getArgument(0));

        BoletaResponse boleta = boletaService.crear(compra("guaumiau10", new ItemCompra(7L, 1)), null);

        assertEquals(3499, boleta.descuento());
        assertEquals(0, boleta.despacho());
        assertEquals(31491, boleta.total());
        assertNull(boleta.usuarioId());
    }

    @Test
    void unCuponInventadoSeRechaza() {
        assertThrows(DatosInvalidosException.class,
                () -> boletaService.crear(compra("GRATIS100", new ItemCompra(4L, 1)), null));
        verify(productos, never()).descontarStock(anyList());
    }

    @Test
    void unaCompraSinStockNoCreaLaBoleta() {
        when(productos.obtener(7L)).thenReturn(new ProductoInfo(7L, "Rascador para gato", "", 34990, 3));
        doThrow(new ReglaNegocioException("No hay stock suficiente de Rascador para gato"))
                .when(productos).descontarStock(anyList());

        assertThrows(ReglaNegocioException.class,
                () -> boletaService.crear(compra("", new ItemCompra(7L, 5)), null));
        verify(boletas, never()).saveAndFlush(any());
    }

    @Test
    void siMsProductosEstaApagadoSeRespondeServicioNoDisponible() {
        when(productos.obtener(1L)).thenThrow(new ServicioNoDisponibleException("El servicio de productos no está disponible"));

        assertThrows(ServicioNoDisponibleException.class,
                () -> boletaService.crear(compra("", new ItemCompra(1L, 1)), null));
        verify(boletas, never()).saveAndFlush(any());
    }

    @Test
    void siFallaElGuardadoSeDevuelveElStock() {
        when(productos.obtener(4L)).thenReturn(new ProductoInfo(4L, "Pelota", "", 2993, 40));
        when(boletas.saveAndFlush(any(Boleta.class))).thenThrow(new RuntimeException("base de datos caída"));

        assertThrows(RuntimeException.class, () -> boletaService.crear(compra("", new ItemCompra(4L, 2)), null));
        verify(productos).reponerStock(anyList());
    }

    @Test
    void alAnularUnaBoletaSeDevuelveElStock() {
        Boleta boleta = boletaGuardada(EstadoBoleta.PAGADA, 3L);
        when(boletas.findById(1L)).thenReturn(Optional.of(boleta));
        when(boletas.save(boleta)).thenReturn(boleta);

        BoletaResponse respuesta = boletaService.cambiarEstado(1L, EstadoBoleta.ANULADA);

        assertEquals("ANULADA", respuesta.estado());
        verify(productos).reponerStock(List.of(new ItemCompra(4L, 2)));
    }

    @Test
    void unaBoletaEntregadaNoSePuedeAnular() {
        when(boletas.findById(1L)).thenReturn(Optional.of(boletaGuardada(EstadoBoleta.ENTREGADA, 3L)));

        assertThrows(ReglaNegocioException.class, () -> boletaService.cambiarEstado(1L, EstadoBoleta.ANULADA));
        verify(productos, never()).reponerStock(anyList());
    }

    @Test
    void unClienteNoPuedeVerLaBoletaDeOtro() {
        when(boletas.findById(1L)).thenReturn(Optional.of(boletaGuardada(EstadoBoleta.PAGADA, 3L)));

        assertThrows(AccesoDenegadoException.class,
                () -> boletaService.obtener(1L, new UsuarioToken(9L, "otro@gmail.com", "CLIENTE")));
        assertEquals(1L, boletaService.obtener(1L, new UsuarioToken(2L, "vendedor@duoc.cl", "VENDEDOR")).id());
    }

    private BoletaRequest compra(String cupon, ItemCompra... items) {
        return new BoletaRequest(
                new ClienteDatos("Camila", "Diaz Munoz", "camila@gmail.com"),
                new DireccionDatos("Calle Arturo Prat 88", "", "Region de Valparaiso", "Vina del Mar", ""),
                List.of(items),
                cupon);
    }

    private Boleta boletaGuardada(EstadoBoleta estado, Long usuarioId) {
        Boleta b = new Boleta();
        b.setId(1L);
        b.setEstado(estado);
        b.setUsuarioId(usuarioId);
        b.setNombre("Camila");
        b.setApellidos("Diaz");
        b.setCorreo("camila@gmail.com");
        b.setSubtotal(5986);
        b.setDescuento(0);
        b.setDespacho(3990);
        b.setTotal(9976);
        DetalleBoleta d = new DetalleBoleta();
        d.setProductoId(4L);
        d.setNombreProducto("Pelota");
        d.setCantidad(2);
        d.setPrecioUnitario(2993);
        d.setSubtotal(5986);
        b.agregarDetalle(d);
        return b;
    }
}
