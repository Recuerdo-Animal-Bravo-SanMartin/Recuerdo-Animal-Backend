package cl.duoc.recuerdoanimal.controller;

import cl.duoc.recuerdoanimal.dto.CatalogoDtos.ProductoRequest;
import cl.duoc.recuerdoanimal.dto.CatalogoDtos.ProductoResponse;
import cl.duoc.recuerdoanimal.service.ProductoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Productos")
@RestController
@RequestMapping("/api/productos")
@RequiredArgsConstructor
public class ProductoController {
    private final ProductoService productoService;

    @Operation(summary = "Listar productos")
    @SecurityRequirements
    @GetMapping
    public List<ProductoResponse> findAll() {
        return productoService.findAll();
    }

    @Operation(summary = "Obtener producto")
    @SecurityRequirements
    @GetMapping("/{id}")
    public ProductoResponse findById(@PathVariable Long id) {
        return productoService.findById(id);
    }

    @Operation(summary = "Crear producto [ADMIN]")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductoResponse create(@Valid @RequestBody ProductoRequest req) {
        return productoService.create(req);
    }

    @Operation(summary = "Editar producto [ADMIN]")
    @PutMapping("/{id}")
    public ProductoResponse update(@PathVariable Long id, @Valid @RequestBody ProductoRequest req) {
        return productoService.update(id, req);
    }

    @Operation(summary = "Eliminar producto [ADMIN]")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        productoService.delete(id);
    }
}
