package com.laespuma.lavadero.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class TurnoTest {

    private static final LocalDateTime AHORA = LocalDateTime.of(2027, 3, 22, 10, 0);
    private final Vehiculo vehiculo = new Vehiculo(new Cliente("Ana", "ana@mail.com", "111", false),
            "Gol", "AB 123 CD", TipoVehiculo.SEDAN);

    @Test
    void unTurnoNuevoQuedaPendienteYSinPagar() {
        Turno turno = turno(10, 0, 10, 30, BigDecimal.ZERO);

        assertThat(turno.getEstado()).isEqualTo(EstadoTurno.PENDIENTE);
        assertThat(turno.isPagado()).isFalse();
        assertThat(turno.ocupaLugar()).isTrue();
    }

    @Test
    void laSenaQuedaPendienteSoloSiElServicioLlevaSena() {
        assertThat(turno(10, 0, 11, 0, new BigDecimal("6500")).getEstadoSena()).isEqualTo(EstadoSena.PENDIENTE);
        assertThat(turno(10, 0, 10, 30, BigDecimal.ZERO).getEstadoSena()).isEqualTo(EstadoSena.NO_CORRESPONDE);
    }

    @Test
    void dosTurnosSeSuperponenSiCompartenAlgunInstante() {
        Turno de10a11 = turno(10, 0, 11, 0, BigDecimal.ZERO);

        assertThat(de10a11.seSuperponeCon(turno(10, 15, 11, 0, BigDecimal.ZERO))).isTrue();
        assertThat(de10a11.seSuperponeCon(turno(9, 30, 10, 15, BigDecimal.ZERO))).isTrue();
    }

    @Test
    void unTurnoQueTerminaCuandoOtroEmpiezaNoSeSuperpone() {
        Turno de10a11 = turno(10, 0, 11, 0, BigDecimal.ZERO);

        assertThat(de10a11.seSuperponeCon(turno(11, 0, 11, 30, BigDecimal.ZERO))).isFalse();
        assertThat(de10a11.seSuperponeCon(turno(9, 30, 10, 0, BigDecimal.ZERO))).isFalse();
    }

    private Turno turno(int horaInicio, int minInicio, int horaFin, int minFin, BigDecimal sena) {
        LocalDateTime inicio = LocalDateTime.of(2027, 3, 23, horaInicio, minInicio);
        LocalDateTime fin = LocalDateTime.of(2027, 3, 23, horaFin, minFin);
        Cotizacion cotizacion = new Cotizacion(new BigDecimal("9500"), BigDecimal.ZERO, new BigDecimal("9500"), sena);
        return new Turno(vehiculo, TipoServicio.EXTERIOR, inicio, fin, 1, OrigenReserva.LOCAL, AHORA, cotizacion, null);
    }
}
