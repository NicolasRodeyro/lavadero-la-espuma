package com.laespuma.lavadero.service;

import com.laespuma.lavadero.config.PropiedadesLavadero;
import com.laespuma.lavadero.domain.CalculadoraPrecios;
import com.laespuma.lavadero.domain.Cotizacion;
import com.laespuma.lavadero.domain.EstadoTurno;
import com.laespuma.lavadero.domain.OrigenReserva;
import com.laespuma.lavadero.domain.PoliticaSena;
import com.laespuma.lavadero.domain.ProgramaFidelidad;
import com.laespuma.lavadero.domain.ReglasDisponibilidad;
import com.laespuma.lavadero.domain.ReglasHorario;
import com.laespuma.lavadero.domain.TipoServicio;
import com.laespuma.lavadero.domain.Turno;
import com.laespuma.lavadero.domain.Vehiculo;
import com.laespuma.lavadero.repository.TurnoRepository;
import com.laespuma.lavadero.repository.VehiculoRepository;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;

// Casos de uso de la agenda. Las reglas están en el dominio; acá solo se orquestan.
@Service
public class ServicioTurnos {

    private final TurnoRepository turnos;
    private final VehiculoRepository vehiculos;
    private final ReglasHorario reglasHorario;
    private final ReglasDisponibilidad reglasDisponibilidad;
    private final CalculadoraPrecios calculadora;
    private final PoliticaSena politicaSena;
    private final ProgramaFidelidad fidelidad;
    private final PropiedadesLavadero propiedades;
    private final Clock reloj;

    // Verificar disponibilidad y guardar tiene que ser atómico: si no, dos pedidos simultáneos toman el último lugar.
    private final ReentrantLock lockAgenda = new ReentrantLock();

    public ServicioTurnos(TurnoRepository turnos, VehiculoRepository vehiculos, ReglasHorario reglasHorario,
                          ReglasDisponibilidad reglasDisponibilidad, CalculadoraPrecios calculadora,
                          PoliticaSena politicaSena, ProgramaFidelidad fidelidad, PropiedadesLavadero propiedades,
                          Clock reloj) {
        this.turnos = turnos;
        this.vehiculos = vehiculos;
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

            boolean lavadoGratis = fidelidad.tienePremio(turnos.listarPorCliente(vehiculo.getCliente().getId()));
            Cotizacion cotizacion = calculadora.cotizar(vehiculo, servicio, inicio.toLocalDate(), lavadoGratis);
            Turno turno = new Turno(vehiculo, servicio, inicio, fin, datosServicio.lavadores(), origen, ahora,
                    cotizacion, politicaSena.vencimiento(origen, ahora, inicio));

            reglasDisponibilidad.validar(turno, turnos.listarPorFecha(inicio.toLocalDate()));
            return turnos.guardar(turno);
        });
    }

    public Turno buscar(Long turnoId) {
        actualizarEstados();
        return turnos.buscarPorId(turnoId).orElseThrow(() -> new NoEncontradoException("turno", turnoId));
    }

    // Marca ausentes según el reloj. Se llama antes de cada reserva y además periódicamente (TareasProgramadas).
    public void actualizarEstados() {
        conLockDeAgenda(() -> {
            actualizarEstados(ahora());
            return null;
        });
    }

    private void actualizarEstados(LocalDateTime ahora) {
        Duration tolerancia = Duration.ofMinutes(propiedades.agenda().minutosToleranciaAusente());
        for (Turno turno : turnos.listarPorEstado(EstadoTurno.PENDIENTE)) {
            if (turno.debeMarcarseAusente(ahora, tolerancia)) {
                turno.marcarAusente();
                turnos.guardar(turno);
            }
        }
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
