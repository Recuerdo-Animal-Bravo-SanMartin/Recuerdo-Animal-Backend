package cl.duoc.recuerdoanimal.dto;

import cl.duoc.recuerdoanimal.entity.Usuario;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class AuthDtos {
    private AuthDtos() {}
    public record RefreshRequest(@NotBlank @Size(max=128) String refreshToken) {}

    @Schema(description = "Credenciales de Recuerdo Animal")
    public record LoginRequest(
            @Schema(example = "admin") @NotBlank @Size(max = 60) String usuario,
            @Schema(example = "contraseña-personal") @NotBlank @Size(max = 72) String clave) {}

    public record RegistroRequest(
            @NotBlank @Size(min=4,max=60) @jakarta.validation.constraints.Pattern(regexp="[a-zA-Z0-9._-]+") String usuario,
            @NotBlank @Size(min=2,max=100) String nombre,
            @NotBlank @Size(min=8,max=72) String clave) {}
    public record RegistroResponse(Long id, String usuario) {}

    @Schema(description = "Sesión compatible con el frontend")
    public record SesionResponse(
            Long id,
            String usuario,
            String nombre,
            String rol,
            long expira) {
        public static SesionResponse from(Usuario u, long expira) {
            return new SesionResponse(
                    u.getId(),
                    u.getUsuario(),
                    u.getNombre(),
                    u.getRol().getNombre().toLowerCase(),
                    expira);
        }
    }

    @Schema(description = "Token JWT más datos de la sesión")
    public record AuthResponse(String accessToken, String refreshToken, SesionResponse sesion) {}
}
