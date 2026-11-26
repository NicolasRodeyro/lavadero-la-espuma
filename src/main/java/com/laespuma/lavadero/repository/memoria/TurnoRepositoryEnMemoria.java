package com.laespuma.lavadero.repository.memoria;

import com.laespuma.lavadero.domain.EstadoTurno;
import com.laespuma.lavadero.domain.Turno;
import com.laespuma.lavadero.repository.TurnoRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Predicate;

@Repository
public class TurnoRepositoryEnMemoria implements TurnoRepository {

    private final Map<Long, Turno> turnos = new ConcurrentHashMap<>();
    private final AtomicLong secuencia = new AtomicLong();

    @Override
    public Turno guardar(Turno turno) {
        if (turno.getId() == null) {
            turno.asignarId(secuencia.incrementAndGet());
        }
        turnos.put(turno.getId(), turno);
        return turno;
    }

    @Override
    public Optional<Turno> buscarPorId(Long id) {
        return Optional.ofNullable(turnos.get(id));
    }

    @Override
    public List<Turno> listarPorFecha(LocalDate fecha) {
        return filtrar(t -> t.getFecha().equals(fecha));
    }

    @Override
    public List<Turno> listarPorCliente(Long clienteId) {
        return filtrar(t -> t.getCliente().getId().equals(clienteId));
    }

    @Override
    public List<Turno> listarPorEstado(EstadoTurno estado) {
        return filtrar(t -> t.getEstado() == estado);
    }

    private List<Turno> filtrar(Predicate<Turno> condicion) {
        return turnos.values().stream()
                .filter(condicion)
                .sorted(Comparator.comparing(Turno::getInicio))
                .toList();
    }
}
