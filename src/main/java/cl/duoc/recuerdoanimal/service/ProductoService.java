package cl.duoc.recuerdoanimal.service;

import cl.duoc.recuerdoanimal.dto.CatalogoDtos.ProductoRequest;
import cl.duoc.recuerdoanimal.dto.CatalogoDtos.ProductoResponse;
import cl.duoc.recuerdoanimal.entity.Producto;
import cl.duoc.recuerdoanimal.exception.ApiException;
import cl.duoc.recuerdoanimal.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductoService {
    private final ProductoRepository productoRepository;
    private final CategoriaService categoriaService;

    @Transactional(readOnly = true)
    public List<ProductoResponse> findAll() {
        return productoRepository.findAllByOrderByNombreAsc().stream()
                .map(ProductoResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ProductoResponse findById(Long id) {
        return ProductoResponse.from(get(id));
    }

    public ProductoResponse create(ProductoRequest req) {
        String nombre = req.nombre().trim();
        if (productoRepository.existsByNombreIgnoreCase(nombre)) {
            throw ApiException.conflict("Ya existe un producto con ese nombre");
        }
        Producto p = new Producto();
        aplicar(p, req);
        return ProductoResponse.from(productoRepository.save(p));
    }

    public ProductoResponse update(Long id, ProductoRequest req) {
        Producto p = get(id);
        String nombre = req.nombre().trim();
        if (productoRepository.existsByNombreIgnoreCaseAndIdNot(nombre, id)) {
            throw ApiException.conflict("Ya existe un producto con ese nombre");
        }
        aplicar(p, req);
        return ProductoResponse.from(p);
    }

    public void delete(Long id) {
        productoRepository.delete(get(id));
    }

    private Producto get(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Producto no encontrado"));
    }

    private void aplicar(Producto p, ProductoRequest req) {
        p.setNombre(req.nombre().trim());
        p.setCategoria(categoriaService.getByNombre(req.categoria()));
        p.setPrecio(req.precio());
        p.setDescripcion(limpiarOpcional(req.descripcion()));
        p.setImagenUrl(limpiarOpcional(req.imagenUrl()));
    }

    private String limpiarOpcional(String valor) {
        if (valor == null) return null;
        String limpio = valor.trim();
        return limpio.isEmpty() ? null : limpio;
    }
}
