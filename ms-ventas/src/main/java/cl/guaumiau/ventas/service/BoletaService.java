package cl.guaumiau.ventas.service;

import cl.guaumiau.ventas.client.ProductoInfo;
import cl.guaumiau.ventas.client.ProductosCliente;
import cl.guaumiau.ventas.dto.BoletaRequest;
import cl.guaumiau.ventas.dto.BoletaResponse;
import cl.guaumiau.ventas.dto.ItemCompra;
import cl.guaumiau.ventas.exception.AccesoDenegadoException;
import cl.guaumiau.ventas.exception.DatosInvalidosException;
import cl.guaumiau.ventas.exception.RecursoNoEncontradoException;
import cl.guaumiau.ventas.exception.ReglaNegocioException;
import cl.guaumiau.ventas.model.Boleta;
import cl.guaumiau.ventas.model.DetalleBoleta;
import cl.guaumiau.ventas.model.EstadoBoleta;
import cl.guaumiau.ventas.repository.BoletaRepository;
import cl.guaumiau.ventas.security.UsuarioToken;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BoletaService {

    public static final Map<String, Integer> CUPONES = Map.of("GUAUMIAU10", 10, "MASCOTA5", 5);
    public static final int COSTO_DESPACHO = 3990;
    public static final int MONTO_DESPACHO_GRATIS = 30000;

    private final BoletaRepository boletas;
    private final ProductosCliente productos;

    public BoletaService(BoletaRepository boletas, ProductosCliente productos) {
        this.boletas = boletas;
        this.productos = productos;
    }

    @Transactional
    public BoletaResponse crear(BoletaRequest datos, UsuarioToken sesion) {
        String cupon = datos.cupon() == null ? "" : datos.cupon().trim().toUpperCase();
        if (!cupon.isEmpty() && !CUPONES.containsKey(cupon)) {
            throw new DatosInvalidosException("cupon", "El cupón " + cupon + " no es válido");
        }

        Boleta boleta = new Boleta();
        int subtotal = 0;
        for (ItemCompra item : datos.items()) {
            ProductoInfo producto = productos.obtener(item.productoId());
            DetalleBoleta detalle = new DetalleBoleta();
            detalle.setProductoId(producto.id());
            detalle.setNombreProducto(producto.nombre());
            detalle.setImagen(producto.imagen());
            detalle.setCantidad(item.cantidad());
            detalle.setPrecioUnitario(producto.precioFinal());
            detalle.setSubtotal(producto.precioFinal() * item.cantidad());
            boleta.agregarDetalle(detalle);
            subtotal += detalle.getSubtotal();
        }

        int descuento = (int) Math.round(subtotal * CUPONES.getOrDefault(cupon, 0) / 100.0);
        int despacho = subtotal < MONTO_DESPACHO_GRATIS ? COSTO_DESPACHO : 0;

        boleta.setFecha(LocalDateTime.now());
        boleta.setEstado(EstadoBoleta.PAGADA);
        boleta.setUsuarioId(sesion == null ? null : sesion.id());
        boleta.setNombre(datos.cliente().nombre().trim());
        boleta.setApellidos(datos.cliente().apellidos().trim());
        boleta.setCorreo(datos.cliente().correo().trim().toLowerCase());
        boleta.setCalle(datos.direccion().calle().trim());
        boleta.setDepartamento(datos.direccion().departamento());
        boleta.setRegion(datos.direccion().region());
        boleta.setComuna(datos.direccion().comuna());
        boleta.setIndicaciones(datos.direccion().indicaciones());
        boleta.setCupon(cupon);
        boleta.setSubtotal(subtotal);
        boleta.setDescuento(descuento);
        boleta.setDespacho(despacho);
        boleta.setTotal(subtotal - descuento + despacho);

        productos.descontarStock(datos.items());
        try {
            return BoletaResponse.desde(boletas.saveAndFlush(boleta));
        } catch (RuntimeException e) {
            productos.reponerStock(datos.items());
            throw e;
        }
    }

    @Transactional(readOnly = true)
    public List<BoletaResponse> listar() {
        return boletas.findAllByOrderByFechaDesc().stream().map(BoletaResponse::desde).toList();
    }

    @Transactional(readOnly = true)
    public List<BoletaResponse> deUsuario(Long usuarioId) {
        return boletas.findByUsuarioIdOrderByFechaDesc(usuarioId).stream().map(BoletaResponse::desde).toList();
    }

    @Transactional(readOnly = true)
    public BoletaResponse obtener(Long id, UsuarioToken sesion) {
        Boleta boleta = buscar(id);
        boolean esPersonal = "ADMIN".equals(sesion.rol()) || "VENDEDOR".equals(sesion.rol());
        if (!esPersonal && !sesion.id().equals(boleta.getUsuarioId())) {
            throw new AccesoDenegadoException("Solo puedes ver tus propias compras");
        }
        return BoletaResponse.desde(boleta);
    }

    @Transactional
    public BoletaResponse cambiarEstado(Long id, EstadoBoleta nuevo) {
        Boleta boleta = buscar(id);
        if (nuevo == EstadoBoleta.PAGADA) {
            throw new ReglaNegocioException("Una boleta solo puede pasar a ENVIADA, ENTREGADA o ANULADA");
        }
        if (boleta.getEstado() == EstadoBoleta.ANULADA) {
            throw new ReglaNegocioException("La boleta " + id + " está anulada y ya no se puede cambiar");
        }
        if (boleta.getEstado() == EstadoBoleta.ENTREGADA && nuevo == EstadoBoleta.ANULADA) {
            throw new ReglaNegocioException("No se puede anular una boleta que ya fue entregada");
        }
        if (nuevo == EstadoBoleta.ANULADA) {
            List<ItemCompra> devolver = boleta.getDetalles().stream()
                    .map(d -> new ItemCompra(d.getProductoId(), d.getCantidad()))
                    .toList();
            productos.reponerStock(devolver);
        }
        boleta.setEstado(nuevo);
        return BoletaResponse.desde(boletas.save(boleta));
    }

    private Boleta buscar(Long id) {
        return boletas.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe una boleta con id " + id));
    }
}
