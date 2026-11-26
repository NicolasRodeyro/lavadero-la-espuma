package com.laespuma.lavadero.controller.dto;

import com.laespuma.lavadero.domain.EstadoSena;
import com.laespuma.lavadero.domain.EstadoTurno;
import com.laespuma.lavadero.domain.OrigenReserva;
import com.laespuma.lavadero.domain.TipoServicio;
import com.laespuma.lavadero.domain.Turno;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TurnoResponse(Long id, Long vehiculoId, String matricula, Long clienteId, TipoServicio servicio,
                            LocalDateTime inicio, LocalDateTime fin, EstadoTurno estado, OrigenReserva origen,
                            BigDecimal precio, boolean lavadoGratis, BigDecimal montoSena, EstadoSena estadoSena,
                            LocalDateTime vencimientoSena, BigDecimal saldo, boolean pagado) {

    public static TurnoResponse de(Turno turno) {
        LocalDateTime vencimiento = turno.getEstadoSena() == EstadoSena.NO_CORRESPONDE ? null : turno.getVencimientoSena();
        return new TurnoResponse(turno.getId(), turno.getVehiculo().getId(), turno.getVehiculo().getMatricula(),
                turno.getCliente().getId(), turno.getServicio(), turno.getInicio(), turno.getFin(), turno.getEstado(),
                turno.getOrigen(), turno.getPrecio(), turno.isLavadoGratis(), turno.getMontoSena(),
                turno.getEstadoSena(), vencimiento, turno.saldo(), turno.isPagado());
    }
}
