package cl.duoc.recuerdoanimal;
import cl.duoc.recuerdoanimal.service.PrecioService;
import cl.duoc.recuerdoanimal.exception.ApiException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class PrecioServiceTest {
    private final PrecioService precios = new PrecioService();
    @Test void silver() { assertEquals(55000, precios.calcular("Silver","0-1","Region Metropolitana")); }
    @Test void gold() { assertEquals(105000, precios.calcular("Gold","1-5","Zona 1")); }
    @Test void invalido() { assertThrows(ApiException.class, () -> precios.calcular("Otro","0-1","Zona 1")); }
}
