package cl.guaumiau.ventas.dto;

import cl.guaumiau.ventas.model.Boleta;
import java.time.LocalDateTime;
import java.util.List;

public record BoletaResponse(
        Long id,
        LocalDateTime fecha,
        String estado,
        Long usuarioId,
        ClienteDatos cliente,
        DireccionDatos direccion,
        List<LineaBoleta> items,
        String cupon,
        Integer subtotal,
        Integer descuento,
        Integer despacho,
        Integer total) {

    public static BoletaResponse desde(Boleta b) {
        return new BoletaResponse(
                b.getId(),
                b.getFecha(),
                b.getEstado().name(),
                b.getUsuarioId(),
                new ClienteDatos(b.getNombre(), b.getApellidos(), b.getCorreo()),
                new DireccionDatos(b.getCalle(), b.getDepartamento(), b.getRegion(), b.getComuna(), b.getIndicaciones()),
                b.getDetalles().stream().map(LineaBoleta::desde).toList(),
                b.getCupon(),
                b.getSubtotal(),
                b.getDescuento(),
                b.getDespacho(),
                b.getTotal());
    }
}
