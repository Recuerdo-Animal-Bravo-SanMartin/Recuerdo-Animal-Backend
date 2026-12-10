package cl.duoc.recuerdoanimal.controller;
import cl.duoc.recuerdoanimal.dto.PedidoDtos.*;
import cl.duoc.recuerdoanimal.service.PedidoService;
import cl.duoc.recuerdoanimal.security.AuthUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import java.util.List;
@Tag(name="Pedidos") @RestController @RequestMapping("/api/pedidos") @RequiredArgsConstructor
public class PedidoController {
    private final PedidoService service;
    @Operation(summary="Registrar pedido de demostración") @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public Salida crear(@AuthenticationPrincipal AuthUser user, @Valid @RequestBody Entrada e) { return service.crear(user.id(),e); }
    @Operation(summary="Listar todos los pedidos (admin)") @GetMapping public List<Salida> todos() { return service.todos(); }
    @Operation(summary="Listar pedidos propios") @GetMapping("/mis-pedidos") public List<Salida> propios(@AuthenticationPrincipal AuthUser user) { return service.propios(user.id()); }
}
