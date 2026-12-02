package com.huertohogar.backend.config;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
@Configuration
public class OpenApiConfig {
    // Agrega el botón "Authorize" en Swagger para probar las rutas protegidas con el token JWT.
    private static final String ESQUEMA = "bearerAuth";

    @Bean
    public OpenAPI huertoHogarOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("HuertoHogar API")
                        .version("1.0")
                        .description("API REST de la tienda HuertoHogar (DSY1104 - Evaluación Parcial 3)"))
                .components(new Components().addSecuritySchemes(ESQUEMA, new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")
                        .description("Pega aquí el accessToken que entrega POST /api/v1/auth/login")))
                .addSecurityItem(new SecurityRequirement().addList(ESQUEMA));
    }
}