package com.laespuma.lavadero.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

// Todo lo que necesite "ahora" pide este Clock; los tests lo reemplazan por uno fijo.
@Configuration
public class ConfiguracionReloj {

    @Bean
    public Clock reloj(PropiedadesLavadero propiedades) {
        return Clock.system(propiedades.zonaHoraria());
    }
}
