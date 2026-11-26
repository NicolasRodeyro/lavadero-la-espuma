package com.laespuma.lavadero.service;

import com.laespuma.lavadero.EscenarioLavadero;
import com.laespuma.lavadero.domain.EstadoTurno;
import com.laespuma.lavadero.domain.OrigenReserva;
import com.laespuma.lavadero.domain.ReglaNegocioException;
import com.laespuma.lavadero.domain.TipoServicio;
import com.laespuma.lavadero.domain.TipoVehiculo;
import com.laespuma.lavadero.domain.Turno;
import com.laespuma.lavadero.domain.Vehiculo;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static com.laespuma.lavadero.EscenarioLavadero.martes23;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ServicioTurnosAgendaTest {

    private final EscenarioLavadero escenario = new EscenarioLavadero().conAgendaDelMartes23();

    @Test
    void laReservaCongelaFinLavadoresYPrecio() {
        Turno turno = escenario.reservar(escenario.ah444rs, TipoServicio.COMPLETO, martes23(9, 0));

        assertThat(turno.getFin()).isEqualTo(martes23(10, 0));
        assertThat(turno.getLavadores()).isEqualTo(2);
        assertThat(turno.getPrecio()).isEqualByComparingTo("18000");
    }

    @Test
    void sinBoxLibreSeRechaza() {
        assertRegla(() -> escenario.reservar(escenario.ah444rs, TipoServicio.EXTERIOR, martes23(10, 30)), "SIN_BOX_LIBRE");
    }

    @Test
    void sinLavadoresSuficientesSeRechaza() {
        escenario.reservar(escenario.ah444rs, TipoServicio.COMPLETO, martes23(11, 0));

        assertRegla(() -> escenario.reservar(escenario.ak666vw, TipoServicio.COMPLETO, martes23(11, 30)), "SIN_LAVADORES");
    }

    @Test
    void unAutoNoPuedeTenerDosTurnosElMismoDia() {
        assertRegla(() -> escenario.reservar(escenario.ab123cd, TipoServicio.EXTERIOR, martes23(15, 0)), "UN_TURNO_POR_DIA");
    }

    @Test
    void elTurnoQuedaAusenteALos15MinutosJustosYLiberaElLugar() {
        escenario.reloj.ponerEn(martes23(18, 14));
        escenario.servicioTurnos.actualizarEstados();
        assertThat(escenario.t106.getEstado()).isEqualTo(EstadoTurno.PENDIENTE);

        escenario.reloj.ponerEn(martes23(18, 15));
        escenario.servicioTurnos.actualizarEstados();
        assertThat(escenario.t106.getEstado()).isEqualTo(EstadoTurno.AUSENTE);
        assertThat(escenario.t106.ocupaLugar()).isFalse();
    }

    @Test
    void laReservaActualizaAusentesAntesDeEvaluarLaDisponibilidad() {
        escenario.reloj.ponerEn(martes23(18, 16));

        Turno turno = escenario.reservar(escenario.ah444rs, TipoServicio.EXTERIOR, martes23(18, 30));

        assertThat(turno.getEstado()).isEqualTo(EstadoTurno.PENDIENTE);
        assertThat(escenario.t106.getEstado()).isEqualTo(EstadoTurno.AUSENTE);
    }

    @Test
    void pedidosSimultaneosNoPuedenTomarElMismoUltimoLugar() throws Exception {
        // A las 16:00 hay 2 boxes; con uno ocupado, 10 autos piden a la vez el que queda.
        escenario.reservar(escenario.ah444rs, TipoServicio.EXTERIOR, martes23(16, 0));
        List<Vehiculo> autos = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            autos.add(escenario.vehiculos.guardar(new Vehiculo(escenario.ah444rs.getCliente(), "Gol",
                    "AA " + (100 + i) + " AA", TipoVehiculo.SEDAN)));
        }

        CountDownLatch largada = new CountDownLatch(1);
        ExecutorService hilos = Executors.newFixedThreadPool(autos.size());
        List<Future<Boolean>> resultados = new ArrayList<>();
        for (Vehiculo auto : autos) {
            resultados.add(hilos.submit(intentarReservar(auto, largada)));
        }
        largada.countDown();

        int exitosas = 0;
        for (Future<Boolean> resultado : resultados) {
            if (resultado.get(10, TimeUnit.SECONDS)) {
                exitosas++;
            }
        }
        hilos.shutdown();

        assertThat(exitosas).isEqualTo(1);
        assertThat(escenario.turnos.listarPorFecha(martes23(16, 0).toLocalDate()).stream()
                .filter(t -> t.getInicio().equals(martes23(16, 0)))).hasSize(2);
    }

    private Callable<Boolean> intentarReservar(Vehiculo vehiculo, CountDownLatch largada) {
        return () -> {
            largada.await();
            try {
                escenario.servicioTurnos.reservar(vehiculo.getId(), TipoServicio.EXTERIOR, martes23(16, 0), OrigenReserva.LOCAL);
                return true;
            } catch (ReglaNegocioException e) {
                return false;
            }
        };
    }

    private void assertRegla(Runnable accion, String regla) {
        assertThatThrownBy(accion::run)
                .isInstanceOf(ReglaNegocioException.class)
                .extracting("regla").isEqualTo(regla);
    }
}
