package com.laespuma.lavadero.repository.memoria;

import com.laespuma.lavadero.domain.Cobro;
import com.laespuma.lavadero.repository.CobroRepository;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class CobroRepositoryEnMemoria implements CobroRepository {

    private final Map<Long, Cobro> cobros = new ConcurrentHashMap<>();
    private final AtomicLong secuencia = new AtomicLong();

    @Override
    public Cobro guardar(Cobro cobro) {
        if (cobro.getId() == null) {
            cobro.asignarId(secuencia.incrementAndGet());
        }
        cobros.put(cobro.getId(), cobro);
        return cobro;
    }

    @Override
    public List<Cobro> listarPorTurno(Long turnoId) {
        return cobros.values().stream()
                .filter(c -> c.getTurno().getId().equals(turnoId))
                .sorted(Comparator.comparing(Cobro::getId))
                .toList();
    }
}
