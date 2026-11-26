package com.laespuma.lavadero.repository;

import com.laespuma.lavadero.domain.Vehiculo;

import java.util.List;
import java.util.Optional;

public interface VehiculoRepository {

    Vehiculo guardar(Vehiculo vehiculo);

    Optional<Vehiculo> buscarPorId(Long id);

    Optional<Vehiculo> buscarPorMatricula(String matricula);

    List<Vehiculo> listarPorCliente(Long clienteId);
}
