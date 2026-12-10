package cl.duoc.recuerdoanimal.controller;

import cl.duoc.recuerdoanimal.dto.CatalogoDtos.CategoriaRequest;
import cl.duoc.recuerdoanimal.dto.CatalogoDtos.CategoriaResponse;
import cl.duoc.recuerdoanimal.service.CategoriaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Categorías")
@RestController
@RequestMapping("/api/categorias")
@RequiredArgsConstructor
public class CategoriaController {
    private final CategoriaService categoriaService;

    @Operation(summary = "Listar categorías")
    @SecurityRequirements
    @GetMapping
    public List<CategoriaResponse> findAll() {
        return categoriaService.findAll();
    }

    @Operation(summary = "Obtener categoría")
    @SecurityRequirements
    @GetMapping("/{id}")
    public CategoriaResponse findById(@PathVariable Long id) {
        return categoriaService.findById(id);
    }

    @Operation(summary = "Crear categoría [ADMIN]")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategoriaResponse create(@Valid @RequestBody CategoriaRequest req) {
        return categoriaService.create(req);
    }

    @Operation(summary = "Editar categoría [ADMIN]")
    @PutMapping("/{id}")
    public CategoriaResponse update(@PathVariable Long id, @Valid @RequestBody CategoriaRequest req) {
        return categoriaService.update(id, req);
    }

    @Operation(summary = "Eliminar categoría [ADMIN]")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        categoriaService.delete(id);
    }
}
