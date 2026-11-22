package cl.guaumiau.ventas.config;

import cl.guaumiau.ventas.model.Boleta;
import cl.guaumiau.ventas.model.DetalleBoleta;
import cl.guaumiau.ventas.model.EstadoBoleta;
import cl.guaumiau.ventas.repository.BoletaRepository;
import cl.guaumiau.ventas.service.BoletaService;
import java.time.LocalDateTime;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DatosIniciales implements CommandLineRunner {

    private final BoletaRepository boletas;

    public DatosIniciales(BoletaRepository boletas) {
        this.boletas = boletas;
    }

    @Override
    public void run(String... args) {
        if (boletas.count() > 0) {
            return;
        }
        Boleta primera = boleta("2026-11-06T11:20:00", EstadoBoleta.ENTREGADA, 3L, "Camila", "Diaz Munoz", "camila@gmail.com",
                "Calle Arturo Prat 88", "", "Region de Valparaiso", "Vina del Mar", "", "", 0);
        detalle(primera, 1L, "Alimento perro adulto 15kg", 24990, 1);
        detalle(primera, 4L, "Pelota de goma resistente", 2993, 2);
        boletas.save(primera);

        Boleta segunda = boleta("2026-11-11T18:45:00", EstadoBoleta.ENVIADA, 3L, "Camila", "Diaz Munoz", "camila@gmail.com",
                "Calle Arturo Prat 88", "", "Region de Valparaiso", "Vina del Mar", "Dejar en conserjeria", "", 3990);
        detalle(segunda, 8L, "Shampoo para mascotas 500ml", 5092, 1);
        boletas.save(segunda);

        Boleta tercera = boleta("2026-11-15T09:10:00", EstadoBoleta.PAGADA, null, "Luis", "Rojas Vera", "luis@gmail.com",
                "Los Olmos 22", "Depto 41", "Region Metropolitana de Santiago", "Providencia", "", "GUAUMIAU10", 0);
        detalle(tercera, 7L, "Rascador para gato", 34990, 1);
        detalle(tercera, 2L, "Alimento gato adulto 10kg", 17991, 1);
        boletas.save(tercera);
    }

    private Boleta boleta(String fecha, EstadoBoleta estado, Long usuarioId, String nombre, String apellidos, String correo,
                          String calle, String depto, String region, String comuna, String indicaciones,
                          String cupon, int despacho) {
        Boleta b = new Boleta();
        b.setFecha(LocalDateTime.parse(fecha));
        b.setEstado(estado);
        b.setUsuarioId(usuarioId);
        b.setNombre(nombre);
        b.setApellidos(apellidos);
        b.setCorreo(correo);
        b.setCalle(calle);
        b.setDepartamento(depto);
        b.setRegion(region);
        b.setComuna(comuna);
        b.setIndicaciones(indicaciones);
        b.setCupon(cupon);
        b.setSubtotal(0);
        b.setDescuento(0);
        b.setDespacho(despacho);
        b.setTotal(0);
        return b;
    }

    private void detalle(Boleta boleta, Long productoId, String nombre, int precio, int cantidad) {
        DetalleBoleta d = new DetalleBoleta();
        d.setProductoId(productoId);
        d.setNombreProducto(nombre);
        d.setImagen("/fotos/producto" + productoId + ".png");
        d.setPrecioUnitario(precio);
        d.setCantidad(cantidad);
        d.setSubtotal(precio * cantidad);
        boleta.agregarDetalle(d);
        int subtotal = boleta.getSubtotal() + d.getSubtotal();
        boleta.setSubtotal(subtotal);
        int porcentaje = BoletaService.CUPONES.getOrDefault(boleta.getCupon(), 0);
        int descuento = (int) Math.round(subtotal * porcentaje / 100.0);
        boleta.setDescuento(descuento);
        boleta.setTotal(subtotal - descuento + boleta.getDespacho());
    }
}
