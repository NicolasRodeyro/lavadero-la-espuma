package com.laespuma.lavadero;

import com.laespuma.lavadero.domain.Cotizacion;
import com.laespuma.lavadero.domain.EstadoTurno;
import com.laespuma.lavadero.domain.ReglaNegocioException;
import com.laespuma.lavadero.domain.TipoServicio;
import com.laespuma.lavadero.domain.Turno;
import com.laespuma.lavadero.domain.Vehiculo;
import com.laespuma.lavadero.service.ServicioTurnos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static com.laespuma.lavadero.EscenarioLavadero.martes23;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

// Los 19 casos de la sección 05. "Ahora" es el lunes 22/03/2027 10:00 salvo que el caso diga otra cosa.
class CasosEnunciadoTest {

    private static final LocalDate MIERCOLES_24 = LocalDate.of(2027, 3, 24);
    private static final LocalDate JUEVES_25 = LocalDate.of(2027, 3, 25);
    private static final LocalDate VIERNES_26 = LocalDate.of(2027, 3, 26);
    private static final LocalDate SABADO_27 = LocalDate.of(2027, 3, 27);

    private final EscenarioLavadero escenario = new EscenarioLavadero().conAgendaDelMartes23();
    private final ServicioTurnos servicio = escenario.servicioTurnos;

    @Test
    @DisplayName("C01 Comp AH 444 RS martes 09:00 → aceptado: 2 boxes y 3 lavadores alcanzan")
    void c01() {
        assertAceptado(escenario.ah444rs, TipoServicio.COMPLETO, martes23(9, 0));
    }

    @Test
    @DisplayName("C02 Ext AH 444 RS martes 10:30 → rechazado: no hay box libre")
    void c02() {
        assertRechazado(escenario.ah444rs, TipoServicio.EXTERIOR, martes23(10, 30), "SIN_BOX_LIBRE");
    }

    @Test
    @DisplayName("C03 Comp AH 444 RS martes 11:00 → aceptado: T-103 y T-104 terminan 11:00 justo")
    void c03() {
        assertAceptado(escenario.ah444rs, TipoServicio.COMPLETO, martes23(11, 0));
    }

    @Test
    @DisplayName("C04 Con C03 registrado, Comp AK 666 VW martes 11:30 → rechazado: harían falta 4 lavadores")
    void c04() {
        escenario.reservar(escenario.ah444rs, TipoServicio.COMPLETO, martes23(11, 0));

        assertRechazado(escenario.ak666vw, TipoServicio.COMPLETO, martes23(11, 30), "SIN_LAVADORES");
    }

    @Test
    @DisplayName("C05 Int AH 444 RS martes 17:45 → rechazado: a las 18:15 no hay box libre")
    void c05() {
        assertRechazado(escenario.ah444rs, TipoServicio.INTERIOR, martes23(17, 45), "SIN_BOX_LIBRE");
    }

    @Test
    @DisplayName("C06 Ext AH 444 RS sábado 18:30 → aceptado: termina 19:00 justo")
    void c06() {
        assertAceptado(escenario.ah444rs, TipoServicio.EXTERIOR, SABADO_27.atTime(18, 30));
    }

    @Test
    @DisplayName("C07 Int AH 444 RS sábado 18:30 → rechazado: termina 19:15, después del cierre")
    void c07() {
        assertRechazado(escenario.ah444rs, TipoServicio.INTERIOR, SABADO_27.atTime(18, 30), "TERMINA_DESPUES_DEL_CIERRE");
    }

    @Test
    @DisplayName("C08 Ext AH 444 RS martes 10:10 → rechazado: fuera de la grilla")
    void c08() {
        assertRechazado(escenario.ah444rs, TipoServicio.EXTERIOR, martes23(10, 10), "FUERA_DE_GRILLA");
    }

    @Test
    @DisplayName("C09 Ext AB 123 CD martes 15:00 → rechazado: ya tiene T-101 ese día")
    void c09() {
        assertRechazado(escenario.ab123cd, TipoServicio.EXTERIOR, martes23(15, 0), "UN_TURNO_POR_DIA");
    }

    @Test
    @DisplayName("C10 Ext AH 444 RS miércoles 24/03 → rechazado: feriado")
    void c10() {
        assertRechazado(escenario.ah444rs, TipoServicio.EXTERIOR, MIERCOLES_24.atTime(10, 0), "FERIADO");
    }

    @Test
    @DisplayName("C11 Ext AH 444 RS jueves 25/03 → aceptado: Jueves Santo abre")
    void c11() {
        assertAceptado(escenario.ah444rs, TipoServicio.EXTERIOR, JUEVES_25.atTime(10, 0));
    }

    @Test
    @DisplayName("C12 Ext AH 444 RS viernes 26/03 → rechazado: Viernes Santo es feriado")
    void c12() {
        assertRechazado(escenario.ah444rs, TipoServicio.EXTERIOR, VIERNES_26.atTime(10, 0), "FERIADO");
    }

    @Test
    @DisplayName("C13 Ext AH 444 RS lunes 22/03 09:45 → rechazado: el horario ya pasó")
    void c13() {
        assertRechazado(escenario.ah444rs, TipoServicio.EXTERIOR, LocalDateTime.of(2027, 3, 22, 9, 45), "HORARIO_PASADO");
    }

    @Test
    @DisplayName("C14 Martes 10:20, T-104 en proceso, se intenta cobrar → rechazado: el turno no terminó")
    void c14() {
        escenario.reloj.ponerEn(martes23(10, 20));
        servicio.iniciar(escenario.t104.getId());

        assertThatThrownBy(() -> servicio.cobrar(escenario.t104.getId()))
                .isInstanceOf(ReglaNegocioException.class)
                .extracting("regla").isEqualTo("TURNO_NO_FINALIZADO");
    }

    @Test
    @DisplayName("C15 Comp AK 666 VW sábado → total 21.600, seña 6.500, saldo 15.100")
    void c15() {
        Cotizacion cotizacion = servicio.cotizar(escenario.ak666vw.getId(), TipoServicio.COMPLETO, SABADO_27);

        assertThat(cotizacion.total()).isEqualByComparingTo("21600");
        assertThat(cotizacion.sena()).isEqualByComparingTo("6500");
        assertThat(cotizacion.saldo()).isEqualByComparingTo("15100");
    }

    @Test
    @DisplayName("C16 Ext AE 111 KL jueves 25/03 → $10.300 (11.400 − 10% jubilada = 10.260, redondeado)")
    void c16() {
        Cotizacion cotizacion = servicio.cotizar(escenario.ae111kl.getId(), TipoServicio.EXTERIOR, JUEVES_25);

        assertThat(cotizacion.total()).isEqualByComparingTo("10300");
    }

    @Test
    @DisplayName("C17 Ext AE 111 KL sábado 27/03 → $11.400: el sábado no hay descuento de jubilado")
    void c17() {
        Cotizacion cotizacion = servicio.cotizar(escenario.ae111kl.getId(), TipoServicio.EXTERIOR, SABADO_27);

        assertThat(cotizacion.total()).isEqualByComparingTo("11400");
    }

    @Test
    @DisplayName("C18 Dueño de AB 123 CD y AD 789 HJ con 5 lavados (3 + 2) pide Ext para AD 789 HJ el sábado → $0")
    void c18() {
        EscenarioLavadero conHistorial = new EscenarioLavadero();
        conHistorial.reloj.ponerEn(LocalDateTime.of(2027, 3, 1, 10, 0));
        lavarYCobrar(conHistorial, conHistorial.ab123cd, LocalDateTime.of(2027, 3, 2, 9, 0));
        lavarYCobrar(conHistorial, conHistorial.ab123cd, LocalDateTime.of(2027, 3, 3, 9, 0));
        lavarYCobrar(conHistorial, conHistorial.ab123cd, LocalDateTime.of(2027, 3, 4, 9, 0));
        lavarYCobrar(conHistorial, conHistorial.ad789hj, LocalDateTime.of(2027, 3, 5, 9, 0));
        lavarYCobrar(conHistorial, conHistorial.ad789hj, LocalDateTime.of(2027, 3, 6, 9, 0));
        conHistorial.reloj.ponerEn(EscenarioLavadero.LUNES_22_10HS);

        Turno turno = conHistorial.reservar(conHistorial.ad789hj, TipoServicio.EXTERIOR, SABADO_27.atTime(10, 0));

        assertThat(turno.getPrecio()).isEqualByComparingTo("0");
        assertThat(turno.isLavadoGratis()).isTrue();
    }

    @Test
    @DisplayName("C19 Martes 18:16, nadie trajo la Fiorino de T-106: Ext AH 444 RS 18:30 → aceptado")
    void c19() {
        escenario.reloj.ponerEn(martes23(18, 16));

        assertAceptado(escenario.ah444rs, TipoServicio.EXTERIOR, martes23(18, 30));
        assertThat(escenario.t106.getEstado()).isEqualTo(EstadoTurno.AUSENTE);
    }

    private void lavarYCobrar(EscenarioLavadero e, Vehiculo vehiculo, LocalDateTime inicio) {
        Turno turno = e.reservar(vehiculo, TipoServicio.EXTERIOR, inicio);
        e.reloj.ponerEn(inicio);
        e.servicioTurnos.iniciar(turno.getId());
        e.reloj.ponerEn(inicio.plusMinutes(30));
        e.servicioTurnos.finalizar(turno.getId());
        e.servicioTurnos.cobrar(turno.getId());
    }

    private void assertAceptado(Vehiculo vehiculo, TipoServicio tipoServicio, LocalDateTime inicio) {
        Turno turno = escenario.reservar(vehiculo, tipoServicio, inicio);

        assertThat(turno.getId()).isNotNull();
        assertThat(turno.getEstado()).isEqualTo(EstadoTurno.PENDIENTE);
    }

    private void assertRechazado(Vehiculo vehiculo, TipoServicio tipoServicio, LocalDateTime inicio, String regla) {
        assertThatThrownBy(() -> escenario.reservar(vehiculo, tipoServicio, inicio))
                .isInstanceOf(ReglaNegocioException.class)
                .extracting("regla").isEqualTo(regla);
    }
}
