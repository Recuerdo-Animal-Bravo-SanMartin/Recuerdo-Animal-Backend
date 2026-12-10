package cl.duoc.recuerdoanimal.entity;
import jakarta.persistence.*;
import lombok.*;
@Entity @Table(name="detalles_pedido") @Getter @Setter @NoArgsConstructor
public class DetallePedido {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false) @JoinColumn(name="pedido_id") private Pedido pedido;
    private Long productoId;
    private String nombre;
    private int cantidad;
    private long precioUnitario;
}
