package cl.duoc.recuerdoanimal.repository;
import cl.duoc.recuerdoanimal.entity.RefreshToken;
import org.springframework.data.jpa.repository.*;
import jakarta.persistence.LockModeType;
import java.util.Optional;
public interface RefreshTokenRepository extends JpaRepository<RefreshToken,Long> {
    void deleteByUsuario(cl.duoc.recuerdoanimal.entity.Usuario usuario);
    @Lock(LockModeType.PESSIMISTIC_WRITE) Optional<RefreshToken> findByHash(String hash);
}
