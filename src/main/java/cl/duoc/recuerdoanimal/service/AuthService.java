package cl.duoc.recuerdoanimal.service;

import cl.duoc.recuerdoanimal.dto.AuthDtos.AuthResponse;
import cl.duoc.recuerdoanimal.dto.AuthDtos.LoginRequest;
import cl.duoc.recuerdoanimal.dto.AuthDtos.SesionResponse;
import cl.duoc.recuerdoanimal.entity.Usuario;
import cl.duoc.recuerdoanimal.exception.ApiException;
import cl.duoc.recuerdoanimal.repository.UsuarioRepository;
import cl.duoc.recuerdoanimal.security.AuthUser;
import cl.duoc.recuerdoanimal.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class AuthService {
    private static final int MAX_INTENTOS = 5;
    private static final long BLOQUEO_MS = 60_000;

    private final UsuarioRepository usuarioRepository;
    private final cl.duoc.recuerdoanimal.repository.RolRepository roles;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final String dummyHash;
    private final cl.duoc.recuerdoanimal.repository.RefreshTokenRepository tokens;
    private final java.security.SecureRandom random = new java.security.SecureRandom();
    private final ConcurrentHashMap<String, Intentos> intentos = new ConcurrentHashMap<>();

    public AuthService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder, JwtService jwtService, cl.duoc.recuerdoanimal.repository.RefreshTokenRepository tokens, cl.duoc.recuerdoanimal.repository.RolRepository roles) {
        this.roles = roles;
        this.tokens = tokens;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.dummyHash = passwordEncoder.encode("dummy-password-no-usar");
    }

    @Transactional
    public cl.duoc.recuerdoanimal.dto.AuthDtos.RegistroResponse registrar(cl.duoc.recuerdoanimal.dto.AuthDtos.RegistroRequest req) {
        String login = Usuario.normalizarUsuario(req.usuario());
        if (req.nombre().trim().length() < 2 || req.clave().getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72)
            throw ApiException.badRequest("Nombre o longitud de contraseña inválidos");
        if (java.util.Set.of("admin", "jperez", "cbravo").contains(login) || usuarioRepository.existsByUsuarioIgnoreCase(login))
            throw ApiException.conflict("Nombre de usuario no disponible");
        Usuario u = new Usuario();
        u.setUsuario(login);
        u.setNombre(req.nombre().trim());
        u.setClaveHash(passwordEncoder.encode(req.clave()));
        u.setActivo(true);
        u.setRol(roles.findByNombre(cl.duoc.recuerdoanimal.entity.Rol.USER).orElseThrow());
        u = usuarioRepository.saveAndFlush(u);
        return new cl.duoc.recuerdoanimal.dto.AuthDtos.RegistroResponse(u.getId(), u.getUsuario());
    }

    @Transactional
    public AuthResponse login(LoginRequest req) {
        String login = Usuario.normalizarUsuario(req.usuario());
        long ahora = System.currentTimeMillis();
        Intentos estado = intentos.getOrDefault(login, new Intentos(0, 0));
        if (estado.bloqueadoHasta > ahora) {
            long segundos = Math.max(1, (estado.bloqueadoHasta - ahora + 999) / 1000);
            throw ApiException.tooManyRequests("Demasiados intentos fallidos. Espera " + segundos + " segundos.");
        }
        if (estado.bloqueadoHasta > 0) {
            intentos.remove(login);
        }

        Optional<Usuario> encontrado = usuarioRepository.findByUsuarioIgnoreCase(login);
        boolean coincide = req.clave().getBytes(java.nio.charset.StandardCharsets.UTF_8).length <= 72 && passwordEncoder.matches(req.clave(), encontrado.map(Usuario::getClaveHash).orElse(dummyHash));
        if (encontrado.isEmpty() || !coincide) {
            Intentos nuevo = registrarFallo(login, ahora);
            if (nuevo.bloqueadoHasta > 0) {
                throw ApiException.tooManyRequests("Demasiados intentos fallidos. Espera 60 segundos.");
            }
            throw ApiException.unauthorized("Usuario o contraseña incorrectos.");
        }

        Usuario usuario = encontrado.get();
        if (!usuario.isActivo()) {
            throw ApiException.unauthorized("Tu cuenta está desactivada. Contacta al administrador.");
        }

        intentos.remove(login);
        return emitir(usuario);
    }

    @Transactional(readOnly = true)
    public SesionResponse me(AuthUser me) {
        Usuario usuario = usuarioRepository.findById(me.id())
                .filter(Usuario::isActivo)
                .orElseThrow(() -> ApiException.unauthorized("Usuario no disponible"));
        return SesionResponse.from(usuario, me.expira());
    }

    private String hash(String raw) {
        try { return java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(raw.getBytes(java.nio.charset.StandardCharsets.UTF_8))); }
        catch (java.security.NoSuchAlgorithmException e) { throw new IllegalStateException(e); }
    }

    private AuthResponse emitir(Usuario usuario) {
        String jwt = jwtService.generate(usuario);
        long expira = jwtService.parseClaims(jwt).orElseThrow().getExpiration().getTime();
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String raw = java.util.Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        var token = new cl.duoc.recuerdoanimal.entity.RefreshToken();
        token.setHash(hash(raw)); token.setUsuario(usuario);
        token.setExpira(System.currentTimeMillis() + 86_400_000L);
        tokens.save(token);
        return new AuthResponse(jwt, raw, SesionResponse.from(usuario, expira));
    }

    @Transactional
    public AuthResponse refresh(String raw) {
        var token = tokens.findByHash(hash(raw)).filter(t -> t.getExpira() > System.currentTimeMillis() && t.getUsuario().isActivo())
            .orElseThrow(() -> ApiException.unauthorized("Sesión vencida"));
        tokens.delete(token);
        return emitir(token.getUsuario());
    }

    @Transactional
    public void logout(String raw) { tokens.findByHash(hash(raw)).ifPresent(tokens::delete); }

    private Intentos registrarFallo(String login, long ahora) {
        return intentos.compute(login, (k, anterior) -> {
            int cantidad;
            if (anterior == null) {
                cantidad = 1;
            } else if (anterior.bloqueadoHasta > 0 && anterior.bloqueadoHasta <= ahora) {
                cantidad = 1;
            } else {
                cantidad = anterior.cantidad + 1;
            }
            if (cantidad >= MAX_INTENTOS) return new Intentos(cantidad, ahora + BLOQUEO_MS);
            return new Intentos(cantidad, 0);
        });
    }

    private record Intentos(int cantidad, long bloqueadoHasta) {}
}
