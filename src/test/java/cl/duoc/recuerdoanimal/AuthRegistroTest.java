package cl.duoc.recuerdoanimal;

import cl.duoc.recuerdoanimal.dto.AuthDtos.RegistroRequest;
import cl.duoc.recuerdoanimal.entity.Rol;
import cl.duoc.recuerdoanimal.entity.Usuario;
import cl.duoc.recuerdoanimal.exception.ApiException;
import cl.duoc.recuerdoanimal.repository.*;
import cl.duoc.recuerdoanimal.security.JwtService;
import cl.duoc.recuerdoanimal.service.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.any;

class AuthRegistroTest {
    private final UsuarioRepository usuarios = mock(UsuarioRepository.class);
    private final RolRepository roles = mock(RolRepository.class);
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    private final AuthService service = new AuthService(usuarios, encoder, mock(JwtService.class), mock(RefreshTokenRepository.class), roles);

    @Test void registraClienteConHashYRolUser() {
        when(roles.findByNombre(Rol.USER)).thenReturn(Optional.of(new Rol(Rol.USER)));
        when(usuarios.saveAndFlush(any(Usuario.class))).thenAnswer(inv -> {
            Usuario u = inv.getArgument(0);
            assertEquals("ana.perez", u.getUsuario());
            assertEquals(Rol.USER, u.getRol().getNombre());
            assertTrue(u.isActivo());
            assertTrue(encoder.matches("clave1234", u.getClaveHash()));
            u.setId(10L);
            return u;
        });
        assertEquals(10L, service.registrar(new RegistroRequest("Ana.Perez", "Ana Pérez", "clave1234")).id());
    }
    @Test void rechazaDuplicado() {
        when(usuarios.existsByUsuarioIgnoreCase("ana.perez")).thenReturn(true);
        assertEquals(409, assertThrows(ApiException.class, () -> service.registrar(new RegistroRequest("Ana.Perez", "Ana Pérez", "clave1234"))).getStatus().value());
        verify(usuarios, never()).saveAndFlush(any());
    }
    @Test void rechazaAdminReservado() {
        assertEquals(409, assertThrows(ApiException.class, () -> service.registrar(new RegistroRequest("ADMIN", "Ana Pérez", "clave1234"))).getStatus().value());
    }
    @Test void rechazaClaveDemasiadoLargaEnBytes() {
        assertEquals(400, assertThrows(ApiException.class, () -> service.registrar(new RegistroRequest("ana.perez", "Ana Pérez", "é".repeat(37)))).getStatus().value());
    }
}
