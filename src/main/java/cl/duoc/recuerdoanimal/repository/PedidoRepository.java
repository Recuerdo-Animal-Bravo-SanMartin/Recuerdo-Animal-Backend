package cl.duoc.recuerdoanimal.repository;
import cl.duoc.recuerdoanimal.entity.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface PedidoRepository extends JpaRepository<Pedido,Long> { List<Pedido> findByUsuarioId(Long id); }
