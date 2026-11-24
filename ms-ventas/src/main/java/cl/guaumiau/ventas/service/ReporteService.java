package cl.guaumiau.ventas.service;

import cl.guaumiau.ventas.dto.ResumenResponse;
import cl.guaumiau.ventas.dto.ResumenResponse.ProductoVendido;
import cl.guaumiau.ventas.dto.ResumenResponse.VentaDia;
import cl.guaumiau.ventas.model.Boleta;
import cl.guaumiau.ventas.model.DetalleBoleta;
import cl.guaumiau.ventas.model.EstadoBoleta;
import cl.guaumiau.ventas.repository.BoletaRepository;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReporteService {

    private final BoletaRepository boletas;

    public ReporteService(BoletaRepository boletas) {
        this.boletas = boletas;
    }

    @Transactional(readOnly = true)
    public ResumenResponse resumen() {
        List<Boleta> todas = boletas.findAll();
        List<Boleta> validas = todas.stream().filter(b -> b.getEstado() != EstadoBoleta.ANULADA).toList();

        long total = validas.stream().mapToLong(Boleta::getTotal).sum();
        long cantidad = validas.size();
        long promedio = cantidad == 0 ? 0 : Math.round((double) total / cantidad);

        Map<Long, ProductoVendido> porProducto = new LinkedHashMap<>();
        Map<String, Long> porDia = new TreeMap<>();
        for (Boleta boleta : validas) {
            porDia.merge(boleta.getFecha().toLocalDate().toString(), (long) boleta.getTotal(), Long::sum);
            for (DetalleBoleta d : boleta.getDetalles()) {
                ProductoVendido anterior = porProducto.get(d.getProductoId());
                long unidades = (anterior == null ? 0 : anterior.unidades()) + d.getCantidad();
                long ingresos = (anterior == null ? 0 : anterior.ingresos()) + d.getSubtotal();
                porProducto.put(d.getProductoId(),
                        new ProductoVendido(d.getProductoId(), d.getNombreProducto(), unidades, ingresos));
            }
        }

        List<ProductoVendido> masVendidos = new ArrayList<>(porProducto.values());
        masVendidos.sort(Comparator.comparingLong(ProductoVendido::unidades).reversed());

        List<VentaDia> dias = porDia.entrySet().stream().map(e -> new VentaDia(e.getKey(), e.getValue())).toList();

        return new ResumenResponse(total, cantidad, promedio, todas.size() - cantidad, masVendidos, dias);
    }
}
