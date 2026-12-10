package cl.duoc.recuerdoanimal.entity;
import jakarta.persistence.*;
import lombok.*;
import java.time.*;
import java.util.*;
@Entity @Table(name="pedidos") @Getter @Setter @NoArgsConstructor
public class Pedido {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false) @JoinColumn(name="usuario_id") private Usuario usuario;
    private String nombre, correo, direccion, telefono, comuna, mascota, tipoMascota, plan, peso, zona;
    private LocalDate fechaServicio;
    private long total;
    private Instant fecha;
    @OneToMany(mappedBy="pedido", cascade=CascadeType.ALL) private List<DetallePedido> items = new ArrayList<>();
}
