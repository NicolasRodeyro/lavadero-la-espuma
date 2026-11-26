package com.laespuma.lavadero.config;

import com.laespuma.lavadero.domain.TipoServicio;
import com.laespuma.lavadero.domain.TipoVehiculo;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;

import static org.assertj.core.api.Assertions.assertThat;

// Verifica que la aplicación levanta y que application.yml se carga bien en PropiedadesLavadero.
@SpringBootTest
class PropiedadesLavaderoTest {

    @Autowired
    private PropiedadesLavadero propiedades;

    @Autowired
    private Clock reloj;

    @Test
    void cargaLaConfiguracionDelLavadero() {
        assertThat(propiedades.agenda().cierre()).isEqualTo(LocalTime.of(19, 0));
        assertThat(propiedades.agenda().diasAbiertos()).doesNotContain(DayOfWeek.SUNDAY, DayOfWeek.MONDAY);
        assertThat(propiedades.agenda().feriados())
                .contains(LocalDate.of(2027, 3, 24), LocalDate.of(2027, 3, 26))
                .doesNotContain(LocalDate.of(2027, 3, 25));
        assertThat(propiedades.servicios().get(TipoServicio.COMPLETO).lavadores()).isEqualTo(2);
        assertThat(propiedades.precios().baseSedan().get(TipoServicio.EXTERIOR)).isEqualByComparingTo("9500");
        assertThat(propiedades.precios().recargoPorcentaje().get(TipoVehiculo.CAMIONETA)).isEqualByComparingTo("40");
        assertThat(propiedades.sena().porcentaje()).isEqualByComparingTo(BigDecimal.valueOf(30));
    }

    @Test
    void elRelojUsaLaZonaDeBuenosAires() {
        assertThat(reloj.getZone()).isEqualTo(ZoneId.of("America/Argentina/Buenos_Aires"));
    }
}
