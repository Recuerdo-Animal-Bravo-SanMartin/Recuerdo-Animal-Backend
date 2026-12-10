package cl.duoc.recuerdoanimal.service;
import cl.duoc.recuerdoanimal.entity.*;
import cl.duoc.recuerdoanimal.repository.*;
import cl.duoc.recuerdoanimal.dto.PedidoDtos.*;
import cl.duoc.recuerdoanimal.exception.ApiException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.*;
@Service @RequiredArgsConstructor @Transactional
public class PedidoService {
    private final PedidoRepository pedidos;
    private final ProductoRepository productos;
    private final UsuarioRepository usuarios;
    private final PrecioService precios;
    public Salida crear(Long usuarioId, Entrada e) {
        Pedido p = new Pedido();
        p.setUsuario(usuarios.findById(usuarioId).filter(Usuario::isActivo).orElseThrow(() -> ApiException.unauthorized("Usuario no disponible")));
        p.setNombre(e.nombre()); p.setCorreo(e.correo()); p.setDireccion(e.direccion()); p.setTelefono(e.telefono()); p.setComuna(e.comuna());
        p.setMascota(e.mascota()); p.setTipoMascota(e.tipoMascota()); p.setFechaServicio(e.fechaServicio());
        p.setPlan(e.plan()); p.setPeso(e.peso()); p.setZona(e.zona()); p.setFecha(Instant.now());
        long total = precios.calcular(e.plan(), e.peso(), e.zona());
        Set<Long> ids = new HashSet<>();
        for (Item i : e.items()) {
            if (!ids.add(i.id())) throw ApiException.badRequest("Producto repetido");
            Producto x = productos.findById(i.id()).orElseThrow(() -> ApiException.badRequest("Producto no disponible"));
            DetallePedido d = new DetallePedido(); d.setPedido(p); d.setProductoId(x.getId()); d.setNombre(x.getNombre());
            d.setCantidad(i.cantidad()); d.setPrecioUnitario(x.getPrecio()); p.getItems().add(d);
            total += (long)x.getPrecio() * i.cantidad();
        }
        p.setTotal(total); return salida(pedidos.save(p));
    }
    private Salida salida(Pedido p) {
        return new Salida(p.getId(),p.getNombre(),p.getTotal(),p.getPlan(),p.getMascota(),p.getFecha(),p.getItems().stream()
            .map(d -> new Detalle(d.getProductoId(),d.getNombre(),d.getCantidad(),d.getPrecioUnitario())).toList());
    }
    @Transactional(readOnly=true) public List<Salida> todos() { return pedidos.findAll().stream().map(this::salida).toList(); }
    @Transactional(readOnly=true) public List<Salida> propios(Long id) { return pedidos.findByUsuarioId(id).stream().map(this::salida).toList(); }
}
