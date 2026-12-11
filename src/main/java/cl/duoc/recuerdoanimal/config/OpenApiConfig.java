package cl.duoc.recuerdoanimal.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.tags.Tag;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {
    public static final String BEARER = "bearerAuth";

    @Bean
    public OpenAPI recuerdoAnimalOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Recuerdo Animal API")
                        .version("1.0.0")
                        .description("""
                                Backend básico de Recuerdo Animal V2, adaptado desde la estructura de ejemplo del profesor.
                                Incluye autenticación JWT, productos y categorías.

                                Para endpoints protegidos: ejecuta POST /api/auth/login, copia el token y usa Authorize.
                                Los clientes pueden crear una cuenta mediante /api/auth/register.
                                """))
                .tags(List.of(
                        new Tag().name("Auth").description("Autenticación JWT"),
                        new Tag().name("Productos").description("Catálogo y mantenedor de productos"),
                        new Tag().name("Categorías").description("Mantenedor de categorías")))
                .addSecurityItem(new SecurityRequirement().addList(BEARER))
                .components(new Components().addSecuritySchemes(BEARER,
                        new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Token obtenido en /api/auth/login")));
    }
}
