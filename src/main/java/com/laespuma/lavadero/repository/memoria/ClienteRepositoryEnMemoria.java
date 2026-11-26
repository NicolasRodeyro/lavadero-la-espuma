package com.laespuma.lavadero.repository.memoria;

import com.laespuma.lavadero.domain.Cliente;
import com.laespuma.lavadero.repository.ClienteRepository;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class ClienteRepositoryEnMemoria implements ClienteRepository {

    private final Map<Long, Cliente> clientes = new ConcurrentHashMap<>();
    private final AtomicLong secuencia = new AtomicLong();

    @Override
    public Cliente guardar(Cliente cliente) {
        if (cliente.getId() == null) {
            cliente.asignarId(secuencia.incrementAndGet());
        }
        clientes.put(cliente.getId(), cliente);
        return cliente;
    }

    @Override
    public Optional<Cliente> buscarPorId(Long id) {
        return Optional.ofNullable(clientes.get(id));
    }

    @Override
    public List<Cliente> listar() {
        return clientes.values().stream()
                .sorted(Comparator.comparing(Cliente::getId))
                .toList();
    }
}
