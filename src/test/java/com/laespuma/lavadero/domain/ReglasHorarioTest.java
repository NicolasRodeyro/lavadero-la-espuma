package com.laespuma.lavadero.domain;

import com.laespuma.lavadero.PropiedadesDePrueba;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ReglasHorarioTest {

    private static final LocalDateTime AHORA = LocalDateTime.of(2027, 3, 22, 10, 0);

    private final ReglasHorario reglas = new ReglasHorario(PropiedadesDePrueba.desdeApplicationYml());

    @Test
    void c06_terminarALas19JustoEstaPermitido() {
        assertThatCode(() -> validar(LocalDateTime.of(2027, 3, 27, 18, 30), 30)).doesNotThrowAnyException();
    }

    @Test
    void c07_terminarDespuesDelCierreSeRechaza() {
        assertRegla(() -> validar(LocalDateTime.of(2027, 3, 27, 18, 30), 45), "TERMINA_DESPUES_DEL_CIERRE");
    }

    @Test
    void c08_fueraDeLaGrillaSeRechaza() {
        assertRegla(() -> validar(LocalDateTime.of(2027, 3, 23, 10, 10), 30), "FUERA_DE_GRILLA");
    }

    @Test
    void c10_el24DeMarzoEsFeriado() {
        assertRegla(() -> validar(LocalDateTime.of(2027, 3, 24, 10, 0), 30), "FERIADO");
    }

    @Test
    void c11_elJuevesSantoAbre() {
        assertThatCode(() -> validar(LocalDateTime.of(2027, 3, 25, 10, 0), 30)).doesNotThrowAnyException();
    }

    @Test
    void c12_elViernesSantoEsFeriado() {
        assertRegla(() -> validar(LocalDateTime.of(2027, 3, 26, 10, 0), 30), "FERIADO");
    }

    @Test
    void c13_unHorarioQueYaPasoSeRechazaAunqueSeaLunes() {
        assertRegla(() -> validar(LocalDateTime.of(2027, 3, 22, 9, 45), 30), "HORARIO_PASADO");
    }

    @Test
    void domingoYLunesEstaCerrado() {
        assertRegla(() -> validar(LocalDateTime.of(2027, 3, 28, 10, 0), 30), "DIA_CERRADO");
        assertRegla(() -> validar(LocalDateTime.of(2027, 3, 29, 10, 0), 30), "DIA_CERRADO");
    }

    @Test
    void antesDeLaAperturaSeRechaza() {
        assertRegla(() -> validar(LocalDateTime.of(2027, 3, 23, 8, 45), 30), "ANTES_DE_APERTURA");
    }

    private void validar(LocalDateTime inicio, int duracionMinutos) {
        reglas.validar(inicio, inicio.plusMinutes(duracionMinutos), AHORA);
    }

    private void assertRegla(Runnable accion, String regla) {
        assertThatThrownBy(accion::run)
                .isInstanceOf(ReglaNegocioException.class)
                .extracting("regla").isEqualTo(regla);
    }
}
