package com.laespuma.lavadero.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// Datos que muestra Swagger UI en /swagger-ui.html.
@Configuration
public class ConfiguracionOpenApi {

    @Bean
    public OpenAPI openApi() {
        return new OpenAPI().info(new Info()
                .title("Lavadero La Espuma")
                .description("Clientes, vehículos, turnos y cobros. Los errores siguen Problem Details (RFC 9457).")
                .version("1.0"));
    }
}
