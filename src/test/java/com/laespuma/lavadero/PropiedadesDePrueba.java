package com.laespuma.lavadero;

import com.laespuma.lavadero.config.PropiedadesLavadero;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.boot.context.properties.source.ConfigurationPropertySources;
import org.springframework.boot.env.YamlPropertySourceLoader;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.io.UncheckedIOException;

// Carga el application.yml real para los tests unitarios, sin levantar Spring.
public final class PropiedadesDePrueba {

    private PropiedadesDePrueba() {
    }

    public static PropiedadesLavadero desdeApplicationYml() {
        try {
            var fuentes = new YamlPropertySourceLoader().load("application", new ClassPathResource("application.yml"));
            return new Binder(ConfigurationPropertySources.from(fuentes))
                    .bind("lavadero", PropiedadesLavadero.class)
                    .get();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
