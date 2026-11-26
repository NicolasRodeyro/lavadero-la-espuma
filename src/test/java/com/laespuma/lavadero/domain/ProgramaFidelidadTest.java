package com.laespuma.lavadero.domain;

import com.laespuma.lavadero.PropiedadesDePrueba;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ProgramaFidelidadTest {

    private final ProgramaFidelidad programa = new ProgramaFidelidad(PropiedadesDePrueba.desdeApplicationYml());
    private final Cliente duenio = new Cliente("Dueño", "duenio@mail.com", "111", true);
    private final Vehiculo ab123cd = new Vehiculo(duenio, "Gol", "AB 123 CD", TipoVehiculo.SEDAN);
    private final Vehiculo ad789hj = new Vehiculo(duenio, "Corsa", "AD 789 HJ", TipoVehiculo.SEDAN);

    @Test
    void c18_cincoLavadosFinalizadosSumandoSusDosAutosDanPremio() {
        List<Turno> turnos = new ArrayList<>();
        agregarFinalizados(turnos, ab123cd, 3);
        agregarFinalizados(turnos, ad789hj, 2);

        assertThat(programa.tienePremio(turnos)).isTrue();
    }

    @Test
    void conCuatroLavadosTodaviaNoHayPremio() {
        List<Turno> turnos = new ArrayList<>();
        agregarFinalizados(turnos, ab123cd, 4);

        assertThat(programa.tienePremio(turnos)).isFalse();
    }

    @Test
    void losTurnosNoFinalizadosNoCuentan() {
        List<Turno> turnos = new ArrayList<>();
        agregarFinalizados(turnos, ab123cd, 4);
        turnos.add(pendiente(ab123cd, false));

        assertThat(programa.tienePremio(turnos)).isFalse();
    }

    @Test
    void despuesDelLavadoGratisSeEmpiezaAContarDeNuevo() {
        List<Turno> turnos = new ArrayList<>();
        agregarFinalizados(turnos, ab123cd, 5);
        turnos.add(finalizado(ab123cd, true));
        agregarFinalizados(turnos, ab123cd, 4);

        assertThat(programa.tienePremio(turnos)).isFalse();

        agregarFinalizados(turnos, ab123cd, 1);
        assertThat(programa.tienePremio(turnos)).isTrue();
    }

    @Test
    void unPremioYaReservadoNoSePuedeUsarDosVeces() {
        List<Turno> turnos = new ArrayList<>();
        agregarFinalizados(turnos, ab123cd, 5);
        turnos.add(pendiente(ab123cd, true));

        assertThat(programa.tienePremio(turnos)).isFalse();
    }

    private void agregarFinalizados(List<Turno> turnos, Vehiculo vehiculo, int cantidad) {
        for (int i = 0; i < cantidad; i++) {
            turnos.add(finalizado(vehiculo, false));
        }
    }

    private Turno finalizado(Vehiculo vehiculo, boolean gratis) {
        Turno turno = pendiente(vehiculo, gratis);
        turno.iniciar();
        turno.finalizar();
        return turno;
    }

    private Turno pendiente(Vehiculo vehiculo, boolean gratis) {
        LocalDateTime inicio = LocalDateTime.of(2027, 3, 23, 9, 0);
        BigDecimal descuento = gratis ? new BigDecimal("9500") : BigDecimal.ZERO;
        Cotizacion cotizacion = new Cotizacion(new BigDecimal("9500"), descuento,
                new BigDecimal("9500").subtract(descuento), BigDecimal.ZERO);
        return new Turno(vehiculo, TipoServicio.EXTERIOR, inicio, inicio.plusMinutes(30), 1,
                OrigenReserva.LOCAL, inicio.minusDays(1), cotizacion, null);
    }
}
