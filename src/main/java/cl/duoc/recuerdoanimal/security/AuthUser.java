package cl.duoc.recuerdoanimal.security;

/** Usuario autenticado disponible dentro de la petición. */
public record AuthUser(Long id, String usuario, String rol, long expira) {}
