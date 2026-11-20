package cl.guaumiau.productos.repository;

import cl.guaumiau.productos.model.Producto;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ProductoRepository extends JpaRepository<Producto, Long> {

    Optional<Producto> findByCodigoIgnoreCase(String codigo);

    boolean existsByCategoriaId(Long categoriaId);

    List<Producto> findByOfertaGreaterThan(Integer oferta);

    @Query("select p from Producto p where p.stock <= p.stockCritico")
    List<Producto> buscarCriticos();
}
