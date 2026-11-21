package cl.guaumiau.productos.service;

import cl.guaumiau.productos.dto.ItemStock;
import cl.guaumiau.productos.dto.ProductoRequest;
import cl.guaumiau.productos.dto.ProductoResponse;
import cl.guaumiau.productos.exception.DatosInvalidosException;
import cl.guaumiau.productos.exception.RecursoNoEncontradoException;
import cl.guaumiau.productos.exception.ReglaNegocioException;
import cl.guaumiau.productos.model.Producto;
import cl.guaumiau.productos.repository.ProductoRepository;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductoService {

    private final ProductoRepository productos;
    private final CategoriaService categoriaService;

    public ProductoService(ProductoRepository productos, CategoriaService categoriaService) {
        this.productos = productos;
        this.categoriaService = categoriaService;
    }

    @Transactional(readOnly = true)
    public List<ProductoResponse> listar(Long categoriaId, String texto) {
        String buscado = texto == null ? "" : texto.trim().toLowerCase();
        return productos.findAll().stream()
                .filter(p -> categoriaId == null || p.getCategoria().getId().equals(categoriaId))
                .filter(p -> buscado.isEmpty()
                        || p.getNombre().toLowerCase().contains(buscado)
                        || p.getCodigo().toLowerCase().contains(buscado)
                        || p.getCategoria().getNombre().toLowerCase().contains(buscado))
                .map(ProductoResponse::desde)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProductoResponse obtener(Long id) {
        return ProductoResponse.desde(buscar(id));
    }

    @Transactional(readOnly = true)
    public List<ProductoResponse> ofertas() {
        return productos.findByOfertaGreaterThan(0).stream().map(ProductoResponse::desde).toList();
    }

    @Transactional(readOnly = true)
    public List<ProductoResponse> criticos() {
        return productos.buscarCriticos().stream().map(ProductoResponse::desde).toList();
    }

    @Transactional
    public ProductoResponse crear(ProductoRequest datos) {
        validar(datos, null);
        Producto producto = new Producto();
        copiar(producto, datos);
        return ProductoResponse.desde(productos.save(producto));
    }

    @Transactional
    public ProductoResponse actualizar(Long id, ProductoRequest datos) {
        Producto producto = buscar(id);
        validar(datos, id);
        copiar(producto, datos);
        return ProductoResponse.desde(productos.save(producto));
    }

    @Transactional
    public void eliminar(Long id) {
        productos.delete(buscar(id));
    }

    @Transactional
    public void descontarStock(List<ItemStock> items) {
        Map<Long, Integer> pedidos = agrupar(items);
        Map<Producto, Integer> aDescontar = new LinkedHashMap<>();
        for (Map.Entry<Long, Integer> pedido : pedidos.entrySet()) {
            Producto producto = buscar(pedido.getKey());
            if (producto.getStock() < pedido.getValue()) {
                String quedan = producto.getStock() == 1 ? "queda 1 unidad" : "quedan " + producto.getStock() + " unidades";
                throw new ReglaNegocioException("No hay stock suficiente de " + producto.getNombre() + ": " + quedan);
            }
            aDescontar.put(producto, pedido.getValue());
        }
        aDescontar.forEach((producto, cantidad) -> producto.setStock(producto.getStock() - cantidad));
        productos.saveAll(aDescontar.keySet());
    }

    @Transactional
    public void reponerStock(List<ItemStock> items) {
        agrupar(items).forEach((id, cantidad) -> productos.findById(id).ifPresent(producto -> {
            producto.setStock(producto.getStock() + cantidad);
            productos.save(producto);
        }));
    }

    private Map<Long, Integer> agrupar(List<ItemStock> items) {
        Map<Long, Integer> pedidos = new LinkedHashMap<>();
        for (ItemStock item : items) {
            pedidos.merge(item.productoId(), item.cantidad(), Integer::sum);
        }
        return pedidos;
    }

    private void validar(ProductoRequest datos, Long idActual) {
        int oferta = datos.oferta() == null ? 0 : datos.oferta();
        if (oferta < 0 || oferta > 90) {
            throw new DatosInvalidosException("oferta", "La oferta debe ser un porcentaje entre 0 y 90, así el precio con descuento siempre es menor al normal");
        }
        productos.findByCodigoIgnoreCase(datos.codigo().trim())
                .filter(otro -> !otro.getId().equals(idActual))
                .ifPresent(otro -> {
                    throw new ReglaNegocioException("Ya existe un producto con el código " + otro.getCodigo());
                });
    }

    private void copiar(Producto producto, ProductoRequest datos) {
        producto.setCodigo(datos.codigo().trim().toUpperCase());
        producto.setNombre(datos.nombre().trim());
        producto.setDescripcion(datos.descripcion());
        producto.setPrecio(datos.precio());
        producto.setOferta(datos.oferta() == null ? 0 : datos.oferta());
        producto.setStock(datos.stock());
        producto.setStockCritico(datos.stockCritico());
        producto.setImagen(datos.imagen());
        producto.setCategoria(categoriaService.buscar(datos.categoriaId()));
    }

    private Producto buscar(Long id) {
        return productos.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe un producto con id " + id));
    }
}
