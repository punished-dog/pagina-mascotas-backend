package cl.guaumiau.productos.config;

import cl.guaumiau.productos.model.Categoria;
import cl.guaumiau.productos.model.Producto;
import cl.guaumiau.productos.repository.CategoriaRepository;
import cl.guaumiau.productos.repository.ProductoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DatosIniciales implements CommandLineRunner {

    private final CategoriaRepository categorias;
    private final ProductoRepository productos;

    public DatosIniciales(CategoriaRepository categorias, ProductoRepository productos) {
        this.categorias = categorias;
        this.productos = productos;
    }

    @Override
    public void run(String... args) {
        if (categorias.count() > 0) {
            return;
        }
        Categoria alimentos = categoria("Alimentos", "Alimento seco para perros y gatos de todas las edades.", "/fotos/producto1.png");
        Categoria juguetes = categoria("Juguetes", "Pelotas, rascadores y juguetes para que tu mascota se entretenga.", "/fotos/producto4.png");
        Categoria accesorios = categoria("Accesorios", "Camas, correas y todo lo necesario para el dia a dia.", "/fotos/producto3.png");
        Categoria higiene = categoria("Higiene", "Shampoo, collares antipulgas y cuidado del pelaje.", "/fotos/producto8.png");

        producto("AL001", "Alimento perro adulto 15kg", 24990, 0, 20, 5, 1, alimentos,
                "Alimento completo para perros adultos de razas medianas y grandes. Con pollo y arroz, ayuda a mantener el pelaje sano y una buena digestion.");
        producto("AL002", "Alimento gato adulto 10kg", 19990, 10, 15, 5, 2, alimentos,
                "Alimento seco para gatos adultos. Formula con pescado que ayuda al control de bolas de pelo.");
        producto("CA001", "Cama grande acolchada", 29990, 0, 8, 3, 3, accesorios,
                "Cama de 90x70 cm con relleno acolchado y funda lavable. Ideal para perros medianos y grandes.");
        producto("JU001", "Pelota de goma resistente", 3990, 25, 40, 10, 4, juguetes,
                "Pelota de goma natural que rebota y flota en el agua. Sirve para juegos de buscar y para masajear las encias.");
        producto("CO001", "Collar antipulgas", 8990, 0, 12, 4, 5, higiene,
                "Collar con proteccion de hasta 4 meses contra pulgas y garrapatas. Ajustable para perros y gatos.");
        producto("CO002", "Correa retractil 5 metros", 12990, 20, 10, 3, 6, accesorios,
                "Correa retractil con freno y boton de bloqueo. Soporta mascotas de hasta 25 kilos.");
        producto("RA001", "Rascador para gato", 34990, 0, 3, 4, 7, juguetes,
                "Rascador de tres niveles con cuerda de sisal y una casita en la base. Ayuda a que el gato no rasguñe los muebles.");
        producto("SH001", "Shampoo para mascotas 500ml", 5990, 15, 25, 8, 8, higiene,
                "Shampoo hipoalergenico con avena, apto para perros y gatos desde los 3 meses.");
    }

    private Categoria categoria(String nombre, String descripcion, String imagen) {
        Categoria c = new Categoria();
        c.setNombre(nombre);
        c.setDescripcion(descripcion);
        c.setImagen(imagen);
        return categorias.save(c);
    }

    private void producto(String codigo, String nombre, int precio, int oferta, int stock, int stockCritico,
                          int foto, Categoria categoria, String descripcion) {
        Producto p = new Producto();
        p.setCodigo(codigo);
        p.setNombre(nombre);
        p.setPrecio(precio);
        p.setOferta(oferta);
        p.setStock(stock);
        p.setStockCritico(stockCritico);
        p.setImagen("/fotos/producto" + foto + ".png");
        p.setCategoria(categoria);
        p.setDescripcion(descripcion);
        productos.save(p);
    }
}
