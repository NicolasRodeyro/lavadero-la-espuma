package com.laespuma.lavadero.service;

import com.laespuma.lavadero.config.PropiedadesLavadero;
import com.laespuma.lavadero.domain.CalculadoraPrecios;
import com.laespuma.lavadero.domain.Cobro;
import com.laespuma.lavadero.domain.Cotizacion;
import com.laespuma.lavadero.domain.EstadoSena;
import com.laespuma.lavadero.domain.EstadoTurno;
import com.laespuma.lavadero.domain.OrigenReserva;
import com.laespuma.lavadero.domain.PoliticaSena;
import com.laespuma.lavadero.domain.ProgramaFidelidad;
import com.laespuma.lavadero.domain.ReglasDisponibilidad;
import com.laespuma.lavadero.domain.ReglasHorario;
import com.laespuma.lavadero.domain.TipoServicio;
import com.laespuma.lavadero.domain.Turno;
import com.laespuma.lavadero.domain.Vehiculo;
import com.laespuma.lavadero.repository.CobroRepository;
import com.laespuma.lavadero.repository.TurnoRepository;
import com.laespuma.lavadero.repository.VehiculoRepository;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Consumer;
import java.util.function.Supplier;

// Casos de uso de turnos y cobros. Las reglas están en el dominio; acá solo se orquestan.
@Service
public class ServicioTurnos {

    private final TurnoRepository turnos;
    private final VehiculoRepository vehiculos;
    private final CobroRepository cobros;
    private final ReglasHorario reglasHorario;
    private final ReglasDisponibilidad reglasDisponibilidad;
    private final CalculadoraPrecios calculadora;
    private final PoliticaSena politicaSena;
    private final ProgramaFidelidad fidelidad;
    private final PropiedadesLavadero propiedades;
    private final Clock reloj;

    // Verificar disponibilidad y guardar tiene que ser atómico: si no, dos pedidos simultáneos toman el último lugar.
    // Todas las operaciones que cambian el estado de un turno pasan por el mismo lock.
    private final ReentrantLock lockAgenda = new ReentrantLock();

    public ServicioTurnos(TurnoRepository turnos, VehiculoRepository vehiculos, CobroRepository cobros,
                          ReglasHorario reglasHorario, ReglasDisponibilidad reglasDisponibilidad,
                          CalculadoraPrecios calculadora, PoliticaSena politicaSena, ProgramaFidelidad fidelidad,
                          PropiedadesLavadero propiedades, Clock reloj) {
        this.turnos = turnos;
        this.vehiculos = vehiculos;
        this.cobros = cobros;
        this.reglasHorario = reglasHorario;
        this.reglasDisponibilidad = reglasDisponibilidad;
        this.calculadora = calculadora;
        this.politicaSena = politicaSena;
        this.fidelidad = fidelidad;
        this.propiedades = propiedades;
        this.reloj = reloj;
    }

    public Turno reservar(Long vehiculoId, TipoServicio servicio, LocalDateTime inicio, OrigenReserva origen) {
        return conLockDeAgenda(() -> {
            LocalDateTime ahora = ahora();
            actualizarEstados(ahora);
            Vehiculo vehiculo = buscarVehiculo(vehiculoId);
            PropiedadesLavadero.Servicio datosServicio = propiedades.servicios().get(servicio);
            LocalDateTime fin = inicio.plusMinutes(datosServicio.duracionMinutos());

            reglasHorario.validar(inicio, fin, ahora);

            Cotizacion cotizacion = cotizar(vehiculo, servicio, inicio.toLocalDate());
            Turno turno = new Turno(vehiculo, servicio, inicio, fin, datosServicio.lavadores(), origen, ahora,
                    cotizacion, politicaSena.vencimiento(origen, ahora, inicio));

            reglasDisponibilidad.validar(turno, turnos.listarPorFecha(inicio.toLocalDate()));
            turnos.guardar(turno);

            // En el local la seña se deja en el momento de reservar.
            if (origen == OrigenReserva.LOCAL && turno.getEstadoSena() == EstadoSena.PENDIENTE) {
                cobros.guardar(turno.pagarSena(ahora));
            }
            return turno;
        });
    }

    // Precio que pagaría hoy ese vehículo por ese servicio en esa fecha (con lavado gratis si le toca).
    public Cotizacion cotizar(Long vehiculoId, TipoServicio servicio, LocalDate fecha) {
        return cotizar(buscarVehiculo(vehiculoId), servicio, fecha);
    }

    public Turno buscar(Long turnoId) {
        actualizarEstados();
        return buscarTurno(turnoId);
    }

    public List<Turno> listarPorFecha(LocalDate fecha) {
        actualizarEstados();
        return turnos.listarPorFecha(fecha);
    }

    public Cobro pagarSena(Long turnoId) {
        return conLockDeAgenda(() -> {
            LocalDateTime ahora = ahora();
            actualizarEstados(ahora);
            return cobros.guardar(buscarTurno(turnoId).pagarSena(ahora));
        });
    }

    public Turno iniciar(Long turnoId) {
        return cambiarEstado(turnoId, Turno::iniciar);
    }

    public Turno finalizar(Long turnoId) {
        return cambiarEstado(turnoId, Turno::finalizar);
    }

    public Turno cancelar(Long turnoId) {
        return conLockDeAgenda(() -> {
            LocalDateTime ahora = ahora();
            actualizarEstados(ahora);
            Turno turno = buscarTurno(turnoId);
            turno.cancelar(politicaSena.seDevuelve(ahora, turno.getInicio()));
            return turnos.guardar(turno);
        });
    }

    public Cobro cobrar(Long turnoId) {
        return conLockDeAgenda(() -> cobros.guardar(buscarTurno(turnoId).cobrarSaldo(ahora())));
    }

    public List<Cobro> listarCobros(Long turnoId) {
        buscarTurno(turnoId);
        return cobros.listarPorTurno(turnoId);
    }

    // Marca ausentes y anula reservas con seña vencida. Se llama antes de cada operación y cada minuto (TareasProgramadas).
    public void actualizarEstados() {
        conLockDeAgenda(() -> {
            actualizarEstados(ahora());
            return null;
        });
    }

    private void actualizarEstados(LocalDateTime ahora) {
        Duration tolerancia = Duration.ofMinutes(propiedades.agenda().minutosToleranciaAusente());
        for (Turno turno : turnos.listarPorEstado(EstadoTurno.PENDIENTE)) {
            if (turno.senaVencida(ahora)) {
                turno.anularPorSenaVencida();
                turnos.guardar(turno);
            } else if (turno.debeMarcarseAusente(ahora, tolerancia)) {
                turno.marcarAusente();
                turnos.guardar(turno);
            }
        }
    }

    private Cotizacion cotizar(Vehiculo vehiculo, TipoServicio servicio, LocalDate fecha) {
        boolean lavadoGratis = fidelidad.tienePremio(turnos.listarPorCliente(vehiculo.getCliente().getId()));
        return calculadora.cotizar(vehiculo, servicio, fecha, lavadoGratis);
    }

    private Turno cambiarEstado(Long turnoId, Consumer<Turno> transicion) {
        return conLockDeAgenda(() -> {
            actualizarEstados(ahora());
            Turno turno = buscarTurno(turnoId);
            transicion.accept(turno);
            return turnos.guardar(turno);
        });
    }

    private Turno buscarTurno(Long turnoId) {
        return turnos.buscarPorId(turnoId).orElseThrow(() -> new NoEncontradoException("turno", turnoId));
    }

    private Vehiculo buscarVehiculo(Long vehiculoId) {
        return vehiculos.buscarPorId(vehiculoId).orElseThrow(() -> new NoEncontradoException("vehículo", vehiculoId));
    }

    private LocalDateTime ahora() {
        return LocalDateTime.now(reloj);
    }

    private <T> T conLockDeAgenda(Supplier<T> operacion) {
        lockAgenda.lock();
        try {
            return operacion.get();
        } finally {
            lockAgenda.unlock();
        }
    }
}
