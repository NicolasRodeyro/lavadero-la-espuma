package com.laespuma.lavadero.repository.memoria;

import com.laespuma.lavadero.domain.Vehiculo;
import com.laespuma.lavadero.repository.VehiculoRepository;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class VehiculoRepositoryEnMemoria implements VehiculoRepository {

    private final Map<Long, Vehiculo> vehiculos = new ConcurrentHashMap<>();
    private final AtomicLong secuencia = new AtomicLong();

    @Override
    public Vehiculo guardar(Vehiculo vehiculo) {
        if (vehiculo.getId() == null) {
            vehiculo.asignarId(secuencia.incrementAndGet());
        }
        vehiculos.put(vehiculo.getId(), vehiculo);
        return vehiculo;
    }

    @Override
    public Optional<Vehiculo> buscarPorId(Long id) {
        return Optional.ofNullable(vehiculos.get(id));
    }

    @Override
    public Optional<Vehiculo> buscarPorMatricula(String matricula) {
        String normalizada = Vehiculo.normalizarMatricula(matricula);
        return vehiculos.values().stream()
                .filter(v -> v.getMatricula().equals(normalizada))
                .findFirst();
    }

    @Override
    public List<Vehiculo> listarPorCliente(Long clienteId) {
        return vehiculos.values().stream()
                .filter(v -> v.getCliente().getId().equals(clienteId))
                .sorted(Comparator.comparing(Vehiculo::getId))
                .toList();
    }
}
