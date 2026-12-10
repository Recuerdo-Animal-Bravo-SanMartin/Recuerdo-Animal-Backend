package cl.duoc.recuerdoanimal.dto;

import cl.duoc.recuerdoanimal.entity.Categoria;
import cl.duoc.recuerdoanimal.entity.Producto;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

public final class CatalogoDtos {
    private CatalogoDtos() {}

    @Schema(description = "Datos de una categoría")
    public record CategoriaRequest(
            @Schema(example = "Ánfora")
            @NotBlank @Size(max = 80) String nombre) {}

    @Schema(description = "Categoría")
    public record CategoriaResponse(Long id, String nombre) {
        public static CategoriaResponse from(Categoria c) {
            return new CategoriaResponse(c.getId(), c.getNombre());
        }
    }

    /**
     * El request conserva los mismos nombres de campos que usa Recuerdo Animal V11.
     * La categoría se recibe por nombre para minimizar cambios en el frontend actual.
     */
    @Schema(description = "Datos de un producto")
    public record ProductoRequest(
            @Schema(example = "Ánfora Arcoíris tamaño L")
            @NotBlank @Size(max = 160) String nombre,
            @Schema(example = "Ánfora")
            @NotBlank @Size(max = 80) String categoria,
            @Schema(example = "104500")
            @NotNull @Min(1) @Max(100_000_000) Integer precio,
            @Schema(example = "Ánfora conmemorativa", nullable = true)
            @Size(max = 1000) String descripcion,
            @Schema(example = "/images/anfora-arcoiris.jpg", nullable = true)
            @Size(max = 500) String imagenUrl) {}

    @Schema(description = "Producto compatible con el frontend V11")
    public record ProductoResponse(
            Long id,
            String nombre,
            String categoria,
            Integer precio,
            String descripcion,
            String imagenUrl) {
        public static ProductoResponse from(Producto p) {
            return new ProductoResponse(
                    p.getId(),
                    p.getNombre(),
                    p.getCategoria().getNombre(),
                    p.getPrecio(),
                    p.getDescripcion(),
                    p.getImagenUrl());
        }
    }
}
