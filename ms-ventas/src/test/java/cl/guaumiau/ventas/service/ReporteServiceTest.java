package cl.guaumiau.ventas.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import cl.guaumiau.ventas.dto.ResumenResponse;
import cl.guaumiau.ventas.model.Boleta;
import cl.guaumiau.ventas.model.DetalleBoleta;
import cl.guaumiau.ventas.model.EstadoBoleta;
import cl.guaumiau.ventas.repository.BoletaRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReporteServiceTest {

    @Mock
    private BoletaRepository boletas;

    @InjectMocks
    private ReporteService reporteService;

    @Test
    void lasBoletasAnuladasNoSeCuentanEnLasVentas() {
        when(boletas.findAll()).thenReturn(List.of(
                boleta(EstadoBoleta.PAGADA, 10000, 4L, 2),
                boleta(EstadoBoleta.ENTREGADA, 20000, 4L, 1),
                boleta(EstadoBoleta.ANULADA, 50000, 7L, 1)));

        ResumenResponse resumen = reporteService.resumen();

        assertEquals(30000, resumen.totalVendido());
        assertEquals(2, resumen.cantidadBoletas());
        assertEquals(15000, resumen.ticketPromedio());
        assertEquals(1, resumen.boletasAnuladas());
        assertEquals(1, resumen.masVendidos().size());
        assertEquals(3, resumen.masVendidos().get(0).unidades());
    }

    private Boleta boleta(EstadoBoleta estado, int total, Long productoId, int cantidad) {
        Boleta b = new Boleta();
        b.setEstado(estado);
        b.setTotal(total);
        b.setFecha(LocalDateTime.of(2026, 11, 20, 10, 0));
        DetalleBoleta d = new DetalleBoleta();
        d.setProductoId(productoId);
        d.setNombreProducto("Producto " + productoId);
        d.setCantidad(cantidad);
        d.setSubtotal(total);
        b.agregarDetalle(d);
        return b;
    }
}
