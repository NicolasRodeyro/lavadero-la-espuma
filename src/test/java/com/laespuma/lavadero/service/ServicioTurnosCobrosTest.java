package com.laespuma.lavadero.service;

import com.laespuma.lavadero.EscenarioLavadero;
import com.laespuma.lavadero.domain.Cobro;
import com.laespuma.lavadero.domain.ConceptoCobro;
import com.laespuma.lavadero.domain.EstadoSena;
import com.laespuma.lavadero.domain.EstadoTurno;
import com.laespuma.lavadero.domain.OrigenReserva;
import com.laespuma.lavadero.domain.ReglaNegocioException;
import com.laespuma.lavadero.domain.TipoServicio;
import com.laespuma.lavadero.domain.Turno;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

// Reglas de cobros, seña y estados del turno, con reloj fijo.
class ServicioTurnosCobrosTest {

    private static final LocalDateTime SABADO_27_10HS = LocalDateTime.of(2027, 3, 27, 10, 0);

    private final EscenarioLavadero escenario = new EscenarioLavadero();
    private final ServicioTurnos servicio = escenario.servicioTurnos;

    @Test
    void noSePuedeCobrarUnTurnoQueNoEstaFinalizado() {
        Turno turno = escenario.reservar(escenario.ah444rs, TipoServicio.EXTERIOR, SABADO_27_10HS);

        assertRegla(() -> servicio.cobrar(turno.getId()), "TURNO_NO_FINALIZADO");
        servicio.iniciar(turno.getId());
        assertRegla(() -> servicio.cobrar(turno.getId()), "TURNO_NO_FINALIZADO");
    }

    @Test
    void unTurnoFinalizadoSeCobraUnaSolaVezPorSuPrecioCongelado() {
        Turno turno = escenario.reservar(escenario.ah444rs, TipoServicio.EXTERIOR, SABADO_27_10HS);
        terminar(turno, SABADO_27_10HS.plusMinutes(30));

        Cobro cobro = servicio.cobrar(turno.getId());

        assertThat(cobro.getConcepto()).isEqualTo(ConceptoCobro.SALDO);
        assertThat(cobro.getMonto()).isEqualByComparingTo("9500");
        assertThat(cobro.getFecha()).isEqualTo(SABADO_27_10HS.plusMinutes(30));
        assertThat(turno.isPagado()).isTrue();
        assertRegla(() -> servicio.cobrar(turno.getId()), "TURNO_YA_COBRADO");
    }

    @Test
    void enElLocalLaSenaSeCobraAlReservarYAlRetirarSeCobraElSaldo() {
        Turno turno = escenario.reservar(escenario.ak666vw, TipoServicio.COMPLETO, SABADO_27_10HS);

        assertThat(turno.getEstadoSena()).isEqualTo(EstadoSena.PAGADA);
        assertThat(escenario.cobros.listarPorTurno(turno.getId()))
                .singleElement()
                .satisfies(c -> {
                    assertThat(c.getConcepto()).isEqualTo(ConceptoCobro.SENA);
                    assertThat(c.getMonto()).isEqualByComparingTo("6500");
                });

        terminar(turno, SABADO_27_10HS.plusHours(1));
        assertThat(servicio.cobrar(turno.getId()).getMonto()).isEqualByComparingTo("15100");
    }

    @Test
    void porLaAppLaSenaQuedaPendienteYSePuedePagarDentroDelPlazo() {
        Turno turno = reservarPorApp();
        assertThat(turno.getEstadoSena()).isEqualTo(EstadoSena.PENDIENTE);
        assertRegla(() -> servicio.iniciar(turno.getId()), "SENA_NO_PAGADA");

        escenario.reloj.ponerEn(EscenarioLavadero.LUNES_22_10HS.plusHours(23));
        Cobro sena = servicio.pagarSena(turno.getId());

        assertThat(sena.getMonto()).isEqualByComparingTo("6500");
        assertThat(turno.getEstadoSena()).isEqualTo(EstadoSena.PAGADA);
    }

    @Test
    void porLaAppSiNoPagaLaSenaEn24HorasElTurnoSeCae() {
        Turno turno = reservarPorApp();

        escenario.reloj.ponerEn(EscenarioLavadero.LUNES_22_10HS.plusHours(24));
        servicio.actualizarEstados();

        assertThat(turno.getEstado()).isEqualTo(EstadoTurno.CANCELADO);
        assertThat(turno.getEstadoSena()).isEqualTo(EstadoSena.NO_PAGADA);
        assertRegla(() -> servicio.pagarSena(turno.getId()), "TURNO_NO_PENDIENTE");
    }

    @Test
    void cancelarConDosHorasJustasDevuelveLaSena() {
        Turno turno = escenario.reservar(escenario.ak666vw, TipoServicio.COMPLETO, SABADO_27_10HS);

        escenario.reloj.ponerEn(SABADO_27_10HS.minusHours(2));
        servicio.cancelar(turno.getId());

        assertThat(turno.getEstado()).isEqualTo(EstadoTurno.CANCELADO);
        assertThat(turno.getEstadoSena()).isEqualTo(EstadoSena.DEVUELTA);
        assertThat(turno.ocupaLugar()).isFalse();
    }

    @Test
    void cancelarConMenosDeDosHorasPierdeLaSena() {
        Turno turno = escenario.reservar(escenario.ak666vw, TipoServicio.COMPLETO, SABADO_27_10HS);

        escenario.reloj.ponerEn(SABADO_27_10HS.minusHours(1));
        servicio.cancelar(turno.getId());

        assertThat(turno.getEstadoSena()).isEqualTo(EstadoSena.PERDIDA);
    }

    @Test
    void siNoVienePierdeLaSena() {
        Turno turno = escenario.reservar(escenario.ak666vw, TipoServicio.COMPLETO, SABADO_27_10HS);

        escenario.reloj.ponerEn(SABADO_27_10HS.plusMinutes(15));
        servicio.actualizarEstados();

        assertThat(turno.getEstado()).isEqualTo(EstadoTurno.AUSENTE);
        assertThat(turno.getEstadoSena()).isEqualTo(EstadoSena.PERDIDA);
    }

    @Test
    void noSePuedeCancelarUnTurnoFinalizado() {
        Turno turno = escenario.reservar(escenario.ah444rs, TipoServicio.EXTERIOR, SABADO_27_10HS);
        terminar(turno, SABADO_27_10HS.plusMinutes(30));

        assertRegla(() -> servicio.cancelar(turno.getId()), "TURNO_NO_PENDIENTE");
    }

    @Test
    void unTurnoInexistenteDaNoEncontrado() {
        assertThatThrownBy(() -> servicio.cobrar(999L)).isInstanceOf(NoEncontradoException.class);
    }

    private Turno reservarPorApp() {
        return servicio.reservar(escenario.ak666vw.getId(), TipoServicio.COMPLETO, SABADO_27_10HS, OrigenReserva.APP);
    }

    private void terminar(Turno turno, LocalDateTime horaDeFin) {
        escenario.reloj.ponerEn(turno.getInicio());
        servicio.iniciar(turno.getId());
        escenario.reloj.ponerEn(horaDeFin);
        servicio.finalizar(turno.getId());
    }

    private void assertRegla(Runnable accion, String regla) {
        assertThatThrownBy(accion::run)
                .isInstanceOf(ReglaNegocioException.class)
                .extracting("regla").isEqualTo(regla);
    }
}
