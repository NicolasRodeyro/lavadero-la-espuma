package com.laespuma.lavadero;

import com.laespuma.lavadero.config.PropiedadesLavadero;
import com.laespuma.lavadero.domain.CalculadoraPrecios;
import com.laespuma.lavadero.domain.Cliente;
import com.laespuma.lavadero.domain.OrigenReserva;
import com.laespuma.lavadero.domain.PoliticaSena;
import com.laespuma.lavadero.domain.ProgramaFidelidad;
import com.laespuma.lavadero.domain.ReglasDisponibilidad;
import com.laespuma.lavadero.domain.ReglasHorario;
import com.laespuma.lavadero.domain.TipoServicio;
import com.laespuma.lavadero.domain.TipoVehiculo;
import com.laespuma.lavadero.domain.Turno;
import com.laespuma.lavadero.domain.Vehiculo;
import com.laespuma.lavadero.repository.ClienteRepository;
import com.laespuma.lavadero.repository.CobroRepository;
import com.laespuma.lavadero.repository.TurnoRepository;
import com.laespuma.lavadero.repository.VehiculoRepository;
import com.laespuma.lavadero.repository.memoria.ClienteRepositoryEnMemoria;
import com.laespuma.lavadero.repository.memoria.CobroRepositoryEnMemoria;
import com.laespuma.lavadero.repository.memoria.TurnoRepositoryEnMemoria;
import com.laespuma.lavadero.repository.memoria.VehiculoRepositoryEnMemoria;
import com.laespuma.lavadero.service.ServicioTurnos;

import java.time.LocalDateTime;

// Arma el lavadero sin Spring, con reloj de prueba y los clientes y vehículos de la planilla de octubre.
public class EscenarioLavadero {

    public static final LocalDateTime LUNES_22_10HS = LocalDateTime.of(2027, 3, 22, 10, 0);

    public final RelojDePrueba reloj = new RelojDePrueba(LUNES_22_10HS);
    public final PropiedadesLavadero propiedades = PropiedadesDePrueba.desdeApplicationYml();
    public final ClienteRepository clientes = new ClienteRepositoryEnMemoria();
    public final VehiculoRepository vehiculos = new VehiculoRepositoryEnMemoria();
    public final TurnoRepository turnos = new TurnoRepositoryEnMemoria();
    public final CobroRepository cobros = new CobroRepositoryEnMemoria();
    public final PoliticaSena politicaSena = new PoliticaSena(propiedades);
    public final ServicioTurnos servicioTurnos = new ServicioTurnos(turnos, vehiculos, cobros,
            new ReglasHorario(propiedades), new ReglasDisponibilidad(propiedades),
            new CalculadoraPrecios(propiedades, politicaSena), politicaSena,
            new ProgramaFidelidad(propiedades), propiedades, reloj);

    // El dueño de AB 123 CD y AD 789 HJ es el mismo y es jubilado; AE 111 KL es de una jubilada.
    public final Cliente duenioAb123cd = cliente("Dueño AB 123 CD", true);
    public final Vehiculo ab123cd = vehiculo(duenioAb123cd, "Sedán", "AB 123 CD", TipoVehiculo.SEDAN);
    public final Vehiculo ad789hj = vehiculo(duenioAb123cd, "Sedán", "AD 789 HJ", TipoVehiculo.SEDAN);
    public final Vehiculo ac456fg = vehiculo(cliente("Dueño AC 456 FG", false), "SUV", "AC 456 FG", TipoVehiculo.SUV);
    public final Vehiculo ae111kl = vehiculo(cliente("Dueña AE 111 KL", true), "SUV", "AE 111 KL", TipoVehiculo.SUV);
    public final Vehiculo abc123 = vehiculo(cliente("Dueño ABC 123", false), "Camioneta", "ABC 123", TipoVehiculo.CAMIONETA);
    public final Vehiculo af222mn = vehiculo(cliente("Dueño AF 222 MN", false), "Fiorino", "AF 222 MN", TipoVehiculo.CAMIONETA);
    public final Vehiculo ag333pq = vehiculo(cliente("Dueño AG 333 PQ", false), "Camioneta", "AG 333 PQ", TipoVehiculo.CAMIONETA);
    public final Vehiculo ah444rs = vehiculo(cliente("Dueño AH 444 RS", false), "Sedán", "AH 444 RS", TipoVehiculo.SEDAN);
    public final Vehiculo ak666vw = vehiculo(cliente("Dueño AK 666 VW", false), "SUV", "AK 666 VW", TipoVehiculo.SUV);

    public Turno t101, t102, t103, t104, t105, t106, t107;

    // Agenda del martes 23/03/2027 (sección 05). Las señas de T-103 y T-106 se dejan en el local.
    public EscenarioLavadero conAgendaDelMartes23() {
        t101 = reservar(ab123cd, TipoServicio.EXTERIOR, martes23(9, 0));
        t102 = reservar(ad789hj, TipoServicio.EXTERIOR, martes23(9, 30));
        t103 = reservar(ac456fg, TipoServicio.COMPLETO, martes23(10, 0));
        t104 = reservar(ae111kl, TipoServicio.INTERIOR, martes23(10, 15));
        t105 = reservar(abc123, TipoServicio.EXTERIOR, martes23(11, 0));
        t106 = reservar(af222mn, TipoServicio.COMPLETO, martes23(18, 0));
        t107 = reservar(ag333pq, TipoServicio.EXTERIOR, martes23(18, 15));
        return this;
    }

    public Turno reservar(Vehiculo vehiculo, TipoServicio servicio, LocalDateTime inicio) {
        return servicioTurnos.reservar(vehiculo.getId(), servicio, inicio, OrigenReserva.LOCAL);
    }

    public static LocalDateTime martes23(int hora, int minuto) {
        return LocalDateTime.of(2027, 3, 23, hora, minuto);
    }

    private Cliente cliente(String nombre, boolean jubilado) {
        return clientes.guardar(new Cliente(nombre, "cliente" + (clientes.listar().size() + 1) + "@mail.com", "11-5555-0000", jubilado));
    }

    private Vehiculo vehiculo(Cliente duenio, String modelo, String matricula, TipoVehiculo tipo) {
        return vehiculos.guardar(new Vehiculo(duenio, modelo, matricula, tipo));
    }
}
