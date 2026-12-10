package cl.duoc.recuerdoanimal.config;

import cl.duoc.recuerdoanimal.entity.Categoria;
import cl.duoc.recuerdoanimal.entity.Producto;
import cl.duoc.recuerdoanimal.entity.Rol;
import cl.duoc.recuerdoanimal.entity.Usuario;
import cl.duoc.recuerdoanimal.repository.CategoriaRepository;
import cl.duoc.recuerdoanimal.repository.ProductoRepository;
import cl.duoc.recuerdoanimal.repository.RolRepository;
import cl.duoc.recuerdoanimal.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final RolRepository rolRepository;
    private final UsuarioRepository usuarioRepository;
    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        crearRoles();
        crearUsuarios();
        crearCategorias();
        crearProductos();

        System.out.println("Datos iniciales de Recuerdo Animal verificados.");
    }

    private void crearRoles() {
        if (rolRepository.findByNombre(Rol.ADMIN).isEmpty()) {
            rolRepository.save(new Rol(Rol.ADMIN));
        }

        if (rolRepository.findByNombre(Rol.USER).isEmpty()) {
            rolRepository.save(new Rol(Rol.USER));
        }
    }

    private void crearUsuarios() {
        Rol rolAdmin = rolRepository.findByNombre(Rol.ADMIN).orElseThrow();
        Rol rolUser = rolRepository.findByNombre(Rol.USER).orElseThrow();

        if (!usuarioRepository.existsByUsuarioIgnoreCase("admin")) {
            Usuario admin = new Usuario();
            admin.setUsuario("admin");
            admin.setNombre("Ana Muñoz");
            admin.setClaveHash(passwordEncoder.encode("Admin123"));
            admin.setActivo(true);
            admin.setRol(rolAdmin);
            usuarioRepository.save(admin);
        }

        if (!usuarioRepository.existsByUsuarioIgnoreCase("jperez")) {
            Usuario usuario = new Usuario();
            usuario.setUsuario("jperez");
            usuario.setNombre("Juan Pérez");
            usuario.setClaveHash(passwordEncoder.encode("User123"));
            usuario.setActivo(true);
            usuario.setRol(rolUser);
            usuarioRepository.save(usuario);
        }
    }

    private void crearCategorias() {
        crearCategoria("Ánfora");
        crearCategoria("Urna");
        crearCategoria("Arreglo Floral");
        crearCategoria("Fotografía");
    }

    private void crearCategoria(String nombre) {
        if (!categoriaRepository.existsByNombreIgnoreCase(nombre)) {
            categoriaRepository.save(new Categoria(nombre));
        }
    }

    private void crearProductos() {
        crearProducto("Ánfora Arcoíris tamaño L", 104500,
                "/images/anfora-arcoiris.jpg", "Ánfora");

        crearProducto("Ánfora Arcoíris tamaño M", 87500,
                "/images/anfora-arcoiris.jpg", "Ánfora");

        crearProducto("Ánfora Arcoíris tamaño S", 67500,
                "/images/anfora-arcoiris.jpg", "Ánfora");

        crearProducto("Ánfora Corazón Plata XS", 49900,
                "/images/corazon-plata.jpg", "Ánfora");

        crearProducto("Ánfora Gatito color Blanco", 87500,
                "/images/anfora-gatito-blanco.jpg", "Ánfora");

        crearProducto("Ánfora Gatito color Blanco Mini", 57500,
                "/images/anfora-gatito-blanco.jpg", "Ánfora");

        crearProducto("Ánfora Gatito color Burdeo", 87500,
                "/images/anfora-gatito-burdeo.jpg", "Ánfora");

        crearProducto("Ánfora Gatito color Negro", 87500,
                "/images/g2010-negro-600x600.jpg", "Ánfora");

        crearProducto("Ánfora Gatito color Negro Mini", 57500,
                "/images/g2010-negro-600x600.jpg", "Ánfora");

        crearProducto("Ánfora Huellas Bronce Color Blanco tamaño XS", 30000,
                "/images/una-blanca.jpg", "Ánfora");

        crearProducto("Ánfora Huellas Bronce Color Marfil tamaño M", 63600,
                "/images/una-blanca.jpg", "Ánfora");

        crearProducto("Ánfora Huellas Bronce Color Marfil tamaño S", 53600,
                "/images/una-blanca.jpg", "Ánfora");

        crearProducto("Ánfora Odisea Huellas color Rojo L", 74100,
                "/images/WhatsApp-Image-2023-06-01-at-22.04.04-e1685672157748-300x300.jpeg", "Ánfora");

        crearProducto("Ánfora Odisea Huellas color Rojo M", 61900,
                "/images/WhatsApp-Image-2023-06-01-at-22.04.04-e1685672157748-300x300.jpeg", "Ánfora");

        crearProducto("Ánfora Odisea Huellas color Rojo S", 51900,
                "/images/WhatsApp-Image-2023-06-01-at-22.04.04-e1685672157748-300x300.jpeg", "Ánfora");

        crearProducto("Urna Huella de Madera Pequeña", 39990,
                "/images/WhatsApp-Image-2023-06-01-at-22.01.58-300x300.jpeg", "Urna");

        crearProducto("Urna Huella de Madera Mediana", 54990,
                "/images/WhatsApp-Image-2023-06-01-at-22.01.58-300x300.jpeg", "Urna");

        crearProducto("Urna Recuerdo de Madera Grande", 69990,
                "/images/WhatsApp-Image-2023-06-01-at-22.01.58-300x300.jpeg", "Urna");

        crearProducto("Arreglo Floral Pequeño", 24990,
                "/images/flores.jpeg", "Arreglo Floral");

        crearProducto("Arreglo Floral Mediano", 34990,
                "/images/flores.jpeg", "Arreglo Floral");

        crearProducto("Arreglo Floral Grande", 44990,
                "/images/flores.jpeg", "Arreglo Floral");

        crearProducto("Foto Pequeña 10 x 15 cm", 7999,
                "/images/foto-recuerdo.jpeg", "Fotografía");

        crearProducto("Foto Mediana 15 x 20 cm", 11990,
                "/images/foto-recuerdo.jpeg", "Fotografía");

        crearProducto("Foto Grande 20 x 30 cm", 17990,
                "/images/foto-recuerdo.jpeg", "Fotografía");
    }

    private void crearProducto(
            String nombre,
            Integer precio,
            String imagenUrl,
            String nombreCategoria) {

        if (productoRepository.existsByNombreIgnoreCase(nombre)) {
            return;
        }

        Categoria categoria = categoriaRepository
                .findByNombreIgnoreCase(nombreCategoria)
                .orElseThrow();

        Producto producto = new Producto();
        producto.setNombre(nombre);
        producto.setPrecio(precio);
        producto.setImagenUrl(imagenUrl);
        producto.setCategoria(categoria);

        productoRepository.save(producto);
    }
}