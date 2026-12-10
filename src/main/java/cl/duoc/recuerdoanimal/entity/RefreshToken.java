package cl.duoc.recuerdoanimal.entity;
import jakarta.persistence.*;
import lombok.*;
@Entity @Table(name="refresh_tokens") @Getter @Setter @NoArgsConstructor
public class RefreshToken {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false, unique=true, length=64) private String hash;
    @ManyToOne(optional=false) @JoinColumn(name="usuario_id") private Usuario usuario;
    @Column(nullable=false) private long expira;
}
