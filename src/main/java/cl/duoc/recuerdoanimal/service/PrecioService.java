package cl.duoc.recuerdoanimal.service;
import cl.duoc.recuerdoanimal.exception.ApiException;
import java.util.Map;
import org.springframework.stereotype.Service;
@Service
public class PrecioService {
    private static final Map<String,Integer> PESOS = Map.of("0-1",55000,"1-5",65000,"6-10",75000,"11-15",85000,"16-25",100000,"26-35",120000,"36-45",140000,"46-55",160000,"56-65",180000,"66-75",200000);
    private static final Map<String,Integer> ZONAS = Map.of("Region Metropolitana",0,"Zona 1",5000,"Zona 2",10000,"Zona 3",15000,"Zona 4",20000,"Zona 5",30000);
    public long calcular(String plan, String peso, String zona) {
        if (plan==null || peso==null || zona==null || !PESOS.containsKey(peso) || !ZONAS.containsKey(zona) || !(plan.equals("Silver") || plan.equals("Gold")))
            throw ApiException.badRequest("Configuración inválida");
        return PESOS.get(peso) + ZONAS.get(zona) + (plan.equals("Gold") ? 35000 : 0);
    }
}
