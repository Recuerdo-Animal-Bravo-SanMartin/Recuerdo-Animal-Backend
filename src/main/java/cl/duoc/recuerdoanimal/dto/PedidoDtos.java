package cl.duoc.recuerdoanimal.dto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.*;
import java.util.List;
public final class PedidoDtos {
    private PedidoDtos() {}
    public record Item(@NotNull Long id, @Min(1) @Max(100) int cantidad) {}
    public record Entrada(@NotBlank @Size(max=255) String nombre, @NotBlank @Email @Size(max=255) String correo,
        @NotBlank @Size(max=255) String direccion, @NotBlank @Size(max=255) String telefono, @NotBlank @Size(max=255) String comuna,
        @NotBlank @Size(max=255) String mascota, @NotBlank @Size(max=255) String tipoMascota, @NotNull LocalDate fechaServicio,
        @NotBlank String plan, @NotBlank String peso, @NotBlank String zona, @NotNull @Size(max=100) List<@NotNull @Valid Item> items) {}
    public record Detalle(Long productoId, String nombre, int cantidad, long precioUnitario) {}
    public record Salida(Long id, String nombre, long total, String plan, String mascota, Instant fecha, List<Detalle> items) {}
}
