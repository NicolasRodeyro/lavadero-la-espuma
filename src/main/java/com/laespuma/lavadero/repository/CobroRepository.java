package com.laespuma.lavadero.repository;

import com.laespuma.lavadero.domain.Cobro;

import java.util.List;

public interface CobroRepository {

    Cobro guardar(Cobro cobro);

    List<Cobro> listarPorTurno(Long turnoId);
}
