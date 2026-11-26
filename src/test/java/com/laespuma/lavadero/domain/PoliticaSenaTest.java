package com.laespuma.lavadero.domain;

import com.laespuma.lavadero.PropiedadesDePrueba;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class PoliticaSenaTest {

    private static final LocalDateTime AHORA = LocalDateTime.of(2027, 3, 22, 10, 0);

    private final PoliticaSena politica = new PoliticaSena(PropiedadesDePrueba.desdeApplicationYml());

    @Test
    void enElLocalLaSenaSePagaEnElMomento() {
        LocalDateTime inicio = LocalDateTime.of(2027, 3, 27, 10, 0);

        assertThat(politica.vencimiento(OrigenReserva.LOCAL, AHORA, inicio)).isEqualTo(AHORA);
    }

    @Test
    void porLaAppHay24HorasParaPagarla() {
        LocalDateTime inicio = LocalDateTime.of(2027, 3, 27, 10, 0);

        assertThat(politica.vencimiento(OrigenReserva.APP, AHORA, inicio)).isEqualTo(AHORA.plusHours(24));
    }

    @Test
    void porLaAppConMenosDe24HorasElPlazoEsElInicioDelTurno() {
        LocalDateTime inicio = LocalDateTime.of(2027, 3, 22, 18, 0);

        assertThat(politica.vencimiento(OrigenReserva.APP, AHORA, inicio)).isEqualTo(inicio);
    }

    @Test
    void cancelarConDosHorasJustasDevuelveLaSena() {
        LocalDateTime inicio = LocalDateTime.of(2027, 3, 23, 12, 0);

        assertThat(politica.seDevuelve(LocalDateTime.of(2027, 3, 23, 10, 0), inicio)).isTrue();
        assertThat(politica.seDevuelve(LocalDateTime.of(2027, 3, 23, 10, 1), inicio)).isFalse();
    }
}
