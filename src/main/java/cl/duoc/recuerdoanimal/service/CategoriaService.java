package cl.duoc.recuerdoanimal.service;

import cl.duoc.recuerdoanimal.dto.CatalogoDtos.CategoriaRequest;
import cl.duoc.recuerdoanimal.dto.CatalogoDtos.CategoriaResponse;
import cl.duoc.recuerdoanimal.entity.Categoria;
import cl.duoc.recuerdoanimal.exception.ApiException;
import cl.duoc.recuerdoanimal.repository.CategoriaRepository;
import cl.duoc.recuerdoanimal.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class CategoriaService {
    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;

    @Transactional(readOnly = true)
    public List<CategoriaResponse> findAll() {
        return categoriaRepository.findAllByOrderByNombreAsc().stream()
                .map(CategoriaResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public CategoriaResponse findById(Long id) {
        return CategoriaResponse.from(get(id));
    }

    public CategoriaResponse create(CategoriaRequest req) {
        String nombre = normalizar(req.nombre());
        if (categoriaRepository.existsByNombreIgnoreCase(nombre)) {
            throw ApiException.conflict("Ya existe una categoría con ese nombre");
        }
        return CategoriaResponse.from(categoriaRepository.save(new Categoria(nombre)));
    }

    public CategoriaResponse update(Long id, CategoriaRequest req) {
        Categoria categoria = get(id);
        String nombre = normalizar(req.nombre());
        if (categoriaRepository.existsByNombreIgnoreCaseAndIdNot(nombre, id)) {
            throw ApiException.conflict("Ya existe una categoría con ese nombre");
        }
        // Los productos apuntan a categoria_id. Al renombrar aquí, todos reflejan el nuevo nombre.
        categoria.setNombre(nombre);
        return CategoriaResponse.from(categoria);
    }

    public void delete(Long id) {
        Categoria categoria = get(id);
        if (productoRepository.existsByCategoria_Id(id)) {
            throw ApiException.conflict("No se puede eliminar: existen productos asociados a esta categoría");
        }
        categoriaRepository.delete(categoria);
    }

    public Categoria get(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Categoría no encontrada"));
    }

    public Categoria getByNombre(String nombre) {
        return categoriaRepository.findByNombreIgnoreCase(normalizar(nombre))
                .orElseThrow(() -> ApiException.badRequest("La categoría indicada no existe"));
    }

    private String normalizar(String nombre) {
        String normalizado = nombre == null ? "" : nombre.trim().replaceAll("\\s+", " ");
        if (normalizado.isBlank()) throw ApiException.badRequest("El nombre de la categoría es obligatorio");
        return normalizado;
    }
}
