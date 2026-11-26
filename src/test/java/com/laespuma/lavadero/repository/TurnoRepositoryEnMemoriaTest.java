package com.laespuma.lavadero.repository;

import com.laespuma.lavadero.domain.Cliente;
import com.laespuma.lavadero.domain.Cotizacion;
import com.laespuma.lavadero.domain.EstadoTurno;
import com.laespuma.lavadero.domain.OrigenReserva;
import com.laespuma.lavadero.domain.TipoServicio;
import com.laespuma.lavadero.domain.TipoVehiculo;
import com.laespuma.lavadero.domain.Turno;
import com.laespuma.lavadero.domain.Vehiculo;
import com.laespuma.lavadero.repository.memoria.ClienteRepositoryEnMemoria;
import com.laespuma.lavadero.repository.memoria.TurnoRepositoryEnMemoria;
import com.laespuma.lavadero.repository.memoria.VehiculoRepositoryEnMemoria;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class TurnoRepositoryEnMemoriaTest {

    private final ClienteRepository clientes = new ClienteRepositoryEnMemoria();
    private final VehiculoRepository vehiculos = new VehiculoRepositoryEnMemoria();
    private final TurnoRepository turnos = new TurnoRepositoryEnMemoria();

    @Test
    void asignaIdsCorrelativosAlGuardar() {
        Vehiculo vehiculo = vehiculoDe(cliente("Ana"), "AB 123 CD");

        Turno primero = turnos.guardar(turno(vehiculo, LocalDateTime.of(2027, 3, 23, 9, 0)));
        Turno segundo = turnos.guardar(turno(vehiculo, LocalDateTime.of(2027, 3, 24, 9, 0)));

        assertThat(primero.getId()).isEqualTo(1L);
        assertThat(segundo.getId()).isEqualTo(2L);
        assertThat(turnos.buscarPorId(2L)).contains(segundo);
    }

    @Test
    void listaLosTurnosDeUnDiaOrdenadosPorHora() {
        Vehiculo vehiculo = vehiculoDe(cliente("Ana"), "AB 123 CD");
        Turno tarde = turnos.guardar(turno(vehiculo, LocalDateTime.of(2027, 3, 23, 18, 0)));
        Turno temprano = turnos.guardar(turno(vehiculo, LocalDateTime.of(2027, 3, 23, 9, 0)));
        turnos.guardar(turno(vehiculo, LocalDateTime.of(2027, 3, 25, 9, 0)));

        assertThat(turnos.listarPorFecha(LocalDate.of(2027, 3, 23))).containsExactly(temprano, tarde);
    }

    @Test
    void listaLosTurnosDeUnClienteSumandoTodosSusAutos() {
        Cliente ana = cliente("Ana");
        Turno conElPrimerAuto = turnos.guardar(turno(vehiculoDe(ana, "AB 123 CD"), LocalDateTime.of(2027, 3, 23, 9, 0)));
        Turno conElSegundoAuto = turnos.guardar(turno(vehiculoDe(ana, "AD 789 HJ"), LocalDateTime.of(2027, 3, 24, 9, 0)));
        turnos.guardar(turno(vehiculoDe(cliente("Otro"), "AE 111 KL"), LocalDateTime.of(2027, 3, 23, 10, 0)));

        assertThat(turnos.listarPorCliente(ana.getId())).containsExactly(conElPrimerAuto, conElSegundoAuto);
        assertThat(turnos.listarPorEstado(EstadoTurno.PENDIENTE)).hasSize(3);
    }

    @Test
    void buscaVehiculosPorMatriculaSinImportarEspaciosNiMayusculas() {
        Vehiculo vehiculo = vehiculoDe(cliente("Ana"), "AB 123 CD");

        assertThat(vehiculos.buscarPorMatricula("ab123cd")).contains(vehiculo);
    }

    private Cliente cliente(String nombre) {
        return clientes.guardar(new Cliente(nombre, nombre.toLowerCase() + "@mail.com", "111", false));
    }

    private Vehiculo vehiculoDe(Cliente cliente, String matricula) {
        return vehiculos.guardar(new Vehiculo(cliente, "Gol", matricula, TipoVehiculo.SEDAN));
    }

    private Turno turno(Vehiculo vehiculo, LocalDateTime inicio) {
        Cotizacion cotizacion = new Cotizacion(new BigDecimal("9500"), BigDecimal.ZERO, new BigDecimal("9500"), BigDecimal.ZERO);
        return new Turno(vehiculo, TipoServicio.EXTERIOR, inicio, inicio.plusMinutes(30), 1,
                OrigenReserva.LOCAL, LocalDateTime.of(2027, 3, 22, 10, 0), cotizacion, null);
    }
}
