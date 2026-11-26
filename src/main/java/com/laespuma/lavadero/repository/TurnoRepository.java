package com.laespuma.lavadero.repository;

import com.laespuma.lavadero.domain.EstadoTurno;
import com.laespuma.lavadero.domain.Turno;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TurnoRepository {

    Turno guardar(Turno turno);

    Optional<Turno> buscarPorId(Long id);

    List<Turno> listarPorFecha(LocalDate fecha);

    List<Turno> listarPorCliente(Long clienteId);

    List<Turno> listarPorEstado(EstadoTurno estado);
}
