package cl.guaumiau.ventas.repository;

import cl.guaumiau.ventas.model.DetalleBoleta;
import cl.guaumiau.ventas.model.EstadoBoleta;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DetalleBoletaRepository extends JpaRepository<DetalleBoleta, Long> {

    List<DetalleBoleta> findByBoletaEstadoNot(EstadoBoleta estado);
}
