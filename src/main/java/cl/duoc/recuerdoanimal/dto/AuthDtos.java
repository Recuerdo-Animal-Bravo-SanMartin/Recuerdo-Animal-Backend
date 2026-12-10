package cl.duoc.recuerdoanimal.dto;

import cl.duoc.recuerdoanimal.entity.Usuario;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class AuthDtos {
    private AuthDtos() {}
    public record RefreshRequest(@NotBlank @Size(max=128) String refreshToken) {}

    @Schema(description = "Credenciales de Recuerdo Animal V11")
    public record LoginRequest(
            @Schema(example = "admin") @NotBlank @Size(max = 60) String usuario,
            @Schema(example = "Admin123") @NotBlank @Size(max = 72) String clave) {}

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
