package cl.duoc.recuerdoanimal.config;

import cl.duoc.recuerdoanimal.entity.Rol;
import cl.duoc.recuerdoanimal.entity.Usuario;
import cl.duoc.recuerdoanimal.repository.RolRepository;
import cl.duoc.recuerdoanimal.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final RolRepository rolRepository;
    private final UsuarioRepository usuarioRepository;
    private final cl.duoc.recuerdoanimal.repository.RefreshTokenRepository tokens;
    @org.springframework.beans.factory.annotation.Value("${ADMIN_PASSWORD:}")
    private String adminPassword;
    private final PasswordEncoder passwordEncoder;

    @Override
    @org.springframework.transaction.annotation.Transactional
    public void run(String... args) {
        crearRoles();
        crearUsuarios();

        System.out.println("Datos iniciales de Recuerdo Animal verificados.");
    }

    private void crearRoles() {
        if (rolRepository.findByNombre(Rol.ADMIN).isEmpty()) {
            rolRepository.save(new Rol(Rol.ADMIN));
        }

        if (rolRepository.findByNombre(Rol.USER).isEmpty()) {
            rolRepository.save(new Rol(Rol.USER));
        }
    }

    private void crearUsuarios() {
        String clave = adminPassword;
        if (clave.isBlank() || clave.length() < 12 || clave.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) {
            throw new IllegalStateException("ADMIN_PASSWORD debe tener al menos 12 caracteres y hasta 72 bytes UTF-8");
        }
        Rol rolAdmin = rolRepository.findByNombre(Rol.ADMIN).orElseThrow();
        Usuario admin = usuarioRepository.findByUsuarioIgnoreCase("admin").orElseGet(Usuario::new);
        if (admin.getId() != null && !admin.esAdmin()) {
            throw new IllegalStateException("El usuario reservado admin no tiene rol ADMIN");
        }
        if (admin.getId() == null) {
            admin.setUsuario("admin");
            admin.setNombre("Administrador");
            admin.setRol(rolAdmin);
            admin.setActivo(true);
        }
        if (admin.getClaveHash() == null || !passwordEncoder.matches(clave, admin.getClaveHash())) {
            admin.setClaveHash(passwordEncoder.encode(clave));
            usuarioRepository.save(admin);
            tokens.deleteByUsuario(admin);
        }
        // Desactivar cuentas heredadas únicamente si conservan la clave pública.
        for (String login : java.util.List.of("jperez", "cbravo")) {
            usuarioRepository.findByUsuarioIgnoreCase(login).filter(u -> passwordEncoder.matches("User123", u.getClaveHash())).ifPresent(u -> {
                u.setActivo(false);
                usuarioRepository.save(u);
                tokens.deleteByUsuario(u);
            });
        }
    }
}
